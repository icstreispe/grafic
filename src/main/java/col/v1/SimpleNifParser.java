package col.v1;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class SimpleNifParser {

    public static class NifSubMesh {
        public float[] vertices;
        public float[] normals;
        public float[] uvs;
        public int[] indices;
        public String textureName;
    }

    public static class NifData {
        public List<NifSubMesh> meshes = new ArrayList<>();
    }

    public static NifData parse(InputStream is) throws IOException {
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        byte[] tmp = new byte[8192];
        int r;
        while ((r = is.read(tmp)) != -1) {
            baos.write(tmp, 0, r);
        }
        byte[] data = baos.toByteArray();
        ByteBuffer buf = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);

        // 1. Header text (până la '\n')
        // 1. Header text (până la '\n')
        int pos = 0;
        while (pos < data.length && data[pos] != '\n') {
            pos++;
        }
        pos++;
        buf.position(pos);

        int version = buf.getInt();      // 0x04020200 (v4.2.2.0) sau 0x14000004 (v20.0.0.4)

        // NIF v4.x (Stone.nif, MarkerGold.nif, corn.nif) are doar numBlocks după version!
        if (version < 0x0A000000) {
            NifData result = new NifData();
            String lastFoundTexture = extractTextureFromRawBytes(data);
//            scanGeometriesInV20(buf, lastFoundTexture, result);
            scanGeometriesInV4(buf, lastFoundTexture, result);
            if (result.meshes.isEmpty()) {
                buf.position(pos + 8);
                scanTriStrips(buf, lastFoundTexture, result, false);
            }
            return result;
        }

        byte endian = buf.get();
        int userVersion = buf.getInt();
        int numBlocks = buf.getInt();

//        int version = buf.getInt();      // 0x14000004 = 20.0.0.4

        short numBlockTypes = buf.getShort();
        String[] blockTypes = new String[numBlockTypes];
        for (int i = 0; i < numBlockTypes; i++) {
            blockTypes[i] = readSizedString(buf);
        }

        short[] blockTypeIndex = new short[numBlocks];
        for (int i = 0; i < numBlocks; i++) {
            blockTypeIndex[i] = buf.getShort();
        }

        // Doar versiunile >= 20.2.0.7 au blockSizes în header!
        int[] blockSizes = null;
        if (version >= 0x14020007) {
            blockSizes = new int[numBlocks];
            for (int i = 0; i < numBlocks; i++) {
                blockSizes[i] = buf.getInt();
            }
        }

        if (version >= 0x14010003) {
            int numStrings = buf.getInt();
            int maxStringLen = buf.getInt();
            for (int i = 0; i < numStrings; i++) {
                readSizedString(buf);
            }
        }

        int numGroups = buf.getInt();
        for (int i = 0; i < numGroups; i++) {
            buf.getInt();
        }

        NifData result = new NifData();
        String lastFoundTexture = extractTextureFromRawBytes(data);

        // Dacă avem blockSizes (NIF mai nou), le folosim direct
        if (blockSizes != null) {
            for (int i = 0; i < numBlocks; i++) {
                int blockStart = buf.position();
                String type = blockTypes[blockTypeIndex[i]];
                try {
                    parseGeometryBlock(buf, type, lastFoundTexture, result);
                } catch (Exception ignored) {}
                buf.position(blockStart + blockSizes[i]);
            }
            return result;
        }

        // Pentru NIF 20.0.0.4 (Civ4 / Colonization - fără blockSizes):
        // Scanăm buffer-ul după semnăturile blocurilor de geometrie (NiTriShapeData / NiTriStripsData)
        // Această metodă evită să ne blocăm în zecile de tipuri de noduri de animație/particule din Civ4!
        scanGeometriesInV20(buf, lastFoundTexture, result);

        if (result.meshes.isEmpty()) {
            buf.position(pos + 8);
            scanTriStrips(buf, lastFoundTexture, result, version >= 0x14000000);
        }

        return result;
    }

    private static void parseGeometryBlock(ByteBuffer buf, String type, String tex, NifData result) {
        if ("NiTriShapeData".equals(type)) {
            NifSubMesh sub = parseTriShapeData(buf);
            if (sub != null) {
                sub.textureName = tex;
                result.meshes.add(sub);
            }
        } else if ("NiTriStripsData".equals(type)) {
            NifSubMesh sub = parseTriStripsData(buf);
            if (sub != null) {
                sub.textureName = tex;
                result.meshes.add(sub);
            }
        }
    }

    /**
     * În NIF 20.0.0.4, fiecare bloc de geometrie începe cu:
     * [int groupId = 0] [short numVertices] [byte keepFlags] [byte compressFlags] [byte hasVertices = 1] [float x, y, z ...]
     * Putem valida 100% matematic structura fără să parsam nodurile de animație/oase!
     */
    private static void scanGeometriesInV20(ByteBuffer buf, String defaultTexture, NifData result) {
        int startSearch = buf.position();
        int limit = buf.limit();

        for (int offset = startSearch; offset < limit - 40; offset++) {
            buf.position(offset);
            int groupId = buf.getInt();
            if (groupId != 0) continue;

            short numVerts = buf.getShort();
            if (numVerts < 3 || numVerts > 15000) continue;

            byte keepFlags = buf.get();
            byte compressFlags = buf.get();
            byte hasVertices = buf.get();
            if (hasVertices != 1) continue;

            // Verificăm dacă bytes-ii necesari pentru vertecși încap în fișier
            int vertBytes = numVerts * 12;
            if (offset + 9 + vertBytes + 20 > limit) continue;

            // Verificăm rapid dacă primii 2 vertecși sunt numere float valide și rezonabile
            float x0 = buf.getFloat(), y0 = buf.getFloat(), z0 = buf.getFloat();
            if (!isReasonableCoord(x0) || !isReasonableCoord(y0) || !isReasonableCoord(z0)) continue;

            // Încercăm să parsam blocul complet de la `offset`
            buf.position(offset);
            try {
                NifSubMesh sub = parseTriShapeData(buf);
                if (sub != null && sub.indices != null && sub.indices.length >= 3 && areIndicesValid(sub.indices, numVerts)) {
                    sub.textureName = defaultTexture;
                    result.meshes.add(sub);
                    // Sărim peste blocul deja citit ca să nu-l citim de două ori
                    offset = buf.position() - 1;
                    continue;
                }
            } catch (Exception ignored) {}

            // Dacă nu a fost TriShapeData, încercăm TriStripsData
            buf.position(offset);
            try {
                NifSubMesh sub = parseTriStripsData(buf);
                if (sub != null && sub.indices != null && sub.indices.length >= 3 && areIndicesValid(sub.indices, numVerts)) {
                    sub.textureName = defaultTexture;
                    result.meshes.add(sub);
                    offset = buf.position() - 1;
                }
            } catch (Exception ignored) {}
        }
    }

    private static boolean isReasonableCoord(float v) {
        return !Float.isNaN(v) && !Float.isInfinite(v) && Math.abs(v) < 50000f;
    }

    private static boolean areIndicesValid(int[] indices, int numVerts) {
        for (int idx : indices) {
            if (idx < 0 || idx >= numVerts) return false;
        }
        return true;
    }

    private static String extractTextureFromRawBytes(byte[] data) {
        String raw = new String(data, StandardCharsets.ISO_8859_1);
        String[] exts = {".dds", ".tga", ".bmp"};
        for (String ext : exts) {
            int idx = raw.toLowerCase().indexOf(ext);
            if (idx != -1) {
                int endIdx = idx + ext.length();
                int startIdx = idx;
                while (startIdx > 0 && isValidFileNameChar(raw.charAt(startIdx - 1))) {
                    startIdx--;
                }

                String path = raw.substring(startIdx, endIdx);
                if (path.contains("shadow") || path.contains("gloss") || path.contains("env")) continue;
                int slash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
                return slash >= 0 ? path.substring(slash + 1) : path;
            }
        }
        return null;
    }

    private static boolean isValidFileNameChar(char c) {
        return Character.isLetterOrDigit(c) || c == '_' || c == '-' || c == '.' || c == '/' || c == '\\';
    }

    private static NifSubMesh parseTriShapeData(ByteBuffer buf) {
        NifSubMesh sub = readBaseGeometry(buf);
        if (sub == null) return null;

        short numTriangles = buf.getShort();
        int numTrianglePoints = buf.getInt();
        if (numTriangles <= 0 || numTrianglePoints != numTriangles * 3) return null;

        byte hasTriangles = buf.get();
        if (hasTriangles == 1) {
            sub.indices = new int[numTriangles * 3];
            for (int i = 0; i < numTriangles * 3; i++) {
                sub.indices[i] = Short.toUnsignedInt(buf.getShort());
            }
            return sub;
        }
        return null;
    }

    private static NifSubMesh parseTriStripsData(ByteBuffer buf) {
        NifSubMesh sub = readBaseGeometry(buf);
        if (sub == null) return null;

        short numTriangles = buf.getShort();
        short numStrips = buf.getShort();
        if (numTriangles <= 0 || numStrips <= 0 || numStrips > 2000) return null;

        short[] stripLengths = new short[numStrips];
        for (int i = 0; i < numStrips; i++) {
            stripLengths[i] = buf.getShort();
            if (stripLengths[i] < 3) return null;
        }

        byte hasPoints = buf.get();
        if (hasPoints != 1) return null;

        List<Integer> triList = new ArrayList<>(numTriangles * 3);
        for (int s = 0; s < numStrips; s++) {
            int len = Short.toUnsignedInt(stripLengths[s]);
            int[] strip = new int[len];
            for (int p = 0; p < len; p++) {
                strip[p] = Short.toUnsignedInt(buf.getShort());
            }
            for (int p = 0; p < len - 2; p++) {
                int v0 = strip[p];
                int v1 = strip[p + 1];
                int v2 = strip[p + 2];
                if (v0 == v1 || v1 == v2 || v0 == v2) continue;
                if ((p & 1) == 0) {
                    triList.add(v0);
                    triList.add(v1);
                    triList.add(v2);
                } else {
                    triList.add(v0);
                    triList.add(v2);
                    triList.add(v1);
                }
            }
        }
        sub.indices = triList.stream().mapToInt(Integer::intValue).toArray();
        return sub.indices.length > 0 ? sub : null;
    }
    private static NifSubMesh readBaseGeometry(ByteBuffer buf) {
        int groupId = buf.getInt();
        short numVertices = buf.getShort();
        if (numVertices < 3) return null;
        byte keepFlags = buf.get();
        byte compressFlags = buf.get();
        NifSubMesh sub = new NifSubMesh();
        byte hasVertices = buf.get();
        if (hasVertices != 1) return null;
        sub.vertices = new float[numVertices * 3];
        for (int i = 0; i < numVertices * 3; i++) {
            sub.vertices[i] = buf.getFloat();
        }
        short numUVSets = buf.getShort();
        byte hasNormals = buf.get();
        if (hasNormals == 1) {
            sub.normals = new float[numVertices * 3];
            for (int i = 0; i < numVertices * 3; i++) {
                sub.normals[i] = buf.getFloat();
            }
            if ((numUVSets & 0xF000) != 0) {
                buf.position(buf.position() + numVertices * 6 * 4);
            }
        } else if (hasNormals != 0) {
            return null;
        }
// Bounding sphere (center XYZ + radius)
        buf.position(buf.position() + 16);
        byte hasVertexColors = buf.get();
        if (hasVertexColors == 1) {
            buf.position(buf.position() + numVertices * 4 * 4);
        } else if (hasVertexColors != 0) {
            return null;
        }
        int actualUVSets = numUVSets & 0x003F;
        if (actualUVSets > 0) {
            sub.uvs = new float[numVertices * 2];
            for (int i = 0; i < numVertices * 2; i++) {
                sub.uvs[i] = buf.getFloat();
            }
            if (actualUVSets > 1) {
                buf.position(buf.position() + (actualUVSets - 1) * numVertices * 2 * 4);
            }
        }
        short consistencyFlags = buf.getShort();
        int additionalData = buf.getInt();
        return sub;
    }
    private static String readSizedString(ByteBuffer buf) {
        int len = buf.getInt();
        if (len <= 0 || len > 1024) return "";
        byte[] bytes = new byte[len];
        buf.get(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }

    private static void scanGeometriesInV4(ByteBuffer buf, String defaultTexture, NifData result) {
        int startSearch = buf.position();
        int limit = buf.limit();

        for (int offset = startSearch; offset < limit - 40; offset++) {
            buf.position(offset);
            short numVerts = buf.getShort();
            if (numVerts < 3 || numVerts > 15000) continue;

            byte hasVertices = buf.get();
            if (hasVertices != 1) continue;

            if (offset + 3 + numVerts * 12 + 20 > limit) continue;

            float x0 = buf.getFloat(), y0 = buf.getFloat(), z0 = buf.getFloat();
            if (!isReasonableCoord(x0) || !isReasonableCoord(y0) || !isReasonableCoord(z0)) continue;

            buf.position(offset + 3);
            try {
                NifSubMesh sub = new NifSubMesh();
                sub.vertices = new float[numVerts * 3];
                for (int i = 0; i < numVerts * 3; i++) sub.vertices[i] = buf.getFloat();

                byte hasNormals = buf.get();
                if (hasNormals == 1) {
                    sub.normals = new float[numVerts * 3];
                    for (int i = 0; i < numVerts * 3; i++) sub.normals[i] = buf.getFloat();
                } else if (hasNormals != 0) continue;

                // Bounding sphere (16 bytes)
                buf.position(buf.position() + 16);

                byte hasColors = buf.get();
                if (hasColors == 1) {
                    buf.position(buf.position() + numVerts * 16);
                } else if (hasColors != 0) continue;

                byte numUVSets = buf.get();
                byte hasUVs = buf.get();
                if (hasUVs == 1 && numUVSets > 0) {
                    sub.uvs = new float[numVerts * 2];
                    for (int i = 0; i < numVerts * 2; i++) sub.uvs[i] = buf.getFloat();
                    if (numUVSets > 1) {
                        buf.position(buf.position() + (numUVSets - 1) * numVerts * 8);
                    }
                }

                short numTriangles = buf.getShort();
                int numTriPoints = buf.getInt();
                if (numTriangles > 0 && numTriPoints == numTriangles * 3) {
                    byte hasTriangles = buf.get();
                    if (hasTriangles == 1) {
                        sub.indices = new int[numTriPoints];
                        for (int i = 0; i < numTriPoints; i++) {
                            sub.indices[i] = Short.toUnsignedInt(buf.getShort());
                        }
                        if (areIndicesValid(sub.indices, numVerts)) {
                            sub.textureName = defaultTexture;
                            result.meshes.add(sub);
                            offset = buf.position() - 1;
                        }
                    }
                }
            } catch (Exception ignored) {}
        }
    }

    private static void scanTriStrips(ByteBuffer buf, String defaultTexture, NifData result, boolean isV20) {
        int startSearch = buf.position();
        int limit = buf.limit();

        for (int offset = startSearch; offset < limit - 40; offset++) {
            buf.position(offset);
            if (isV20) {
                int groupId = buf.getInt();
                if (groupId < 0 || groupId > 1000) continue;
            }

            short numVerts = buf.getShort();
            if (numVerts < 3 || numVerts > 15000) continue;

            byte hasVertices = buf.get();
            if (hasVertices != 1) continue;

            if (buf.position() + numVerts * 12 + 24 > limit) continue;

            float x0 = buf.getFloat(), y0 = buf.getFloat(), z0 = buf.getFloat();
            if (!isReasonableCoord(x0) || !isReasonableCoord(y0) || !isReasonableCoord(z0)) continue;

            buf.position(buf.position() - 12);
            try {
                NifSubMesh sub = new NifSubMesh();
                sub.vertices = new float[numVerts * 3];
                for (int i = 0; i < numVerts * 3; i++) sub.vertices[i] = buf.getFloat();

                byte hasNormals = buf.get();
                if (hasNormals == 1) {
                    sub.normals = new float[numVerts * 3];
                    for (int i = 0; i < numVerts * 3; i++) sub.normals[i] = buf.getFloat();
                } else if (hasNormals != 0) continue;

                // Bounding sphere (16 bytes)
                buf.position(buf.position() + 16);

                byte hasColors = buf.get();
                if (hasColors == 1) {
                    buf.position(buf.position() + numVerts * 16);
                } else if (hasColors != 0) continue;

                int numUVSets = isV20 ? Short.toUnsignedInt(buf.getShort()) : Byte.toUnsignedInt(buf.get());
                byte hasUVs = buf.get();
                if (hasUVs == 1 && numUVSets > 0) {
                    sub.uvs = new float[numVerts * 2];
                    for (int i = 0; i < numVerts * 2; i++) sub.uvs[i] = buf.getFloat();
                    if (numUVSets > 1) {
                        buf.position(buf.position() + (numUVSets - 1) * numVerts * 8);
                    }
                }

                // Partea specifică NiTriStripsData:
                short numTriangles = buf.getShort();
                short numStrips = buf.getShort();
                if (numStrips <= 0 || numStrips > 2000 || numTriangles <= 0) continue;

                int[] stripLengths = new int[numStrips];
                int totalPoints = 0;
                for (int s = 0; s < numStrips; s++) {
                    stripLengths[s] = Short.toUnsignedInt(buf.getShort());
                    totalPoints += stripLengths[s];
                }

                byte hasPoints = buf.get();
                if (hasPoints != 1 || buf.position() + totalPoints * 2 > limit) continue;

                List<Integer> triIndices = new ArrayList<>(numTriangles * 3);
                for (int s = 0; s < numStrips; s++) {
                    int len = stripLengths[s];
                    int[] strip = new int[len];
                    for (int k = 0; k < len; k++) {
                        strip[k] = Short.toUnsignedInt(buf.getShort());
                    }
                    // Convertim Triangle Strip -> Triangle List
                    for (int k = 0; k < len - 2; k++) {
                        int a = strip[k], b = strip[k + 1], c = strip[k + 2];
                        if (a == b || b == c || a == c) continue; // triunghi degenerat
                        if ((k & 1) == 0) {
                            triIndices.add(a); triIndices.add(b); triIndices.add(c);
                        } else {
                            triIndices.add(b); triIndices.add(a); triIndices.add(c);
                        }
                    }
                }

                if (!triIndices.isEmpty()) {
                    sub.indices = triIndices.stream().mapToInt(i -> i).toArray();
                    if (areIndicesValid(sub.indices, numVerts)) {
                        sub.textureName = defaultTexture;
                        result.meshes.add(sub);
                        offset = buf.position() - 1;
                    }
                }
            } catch (Exception ignored) {}
        }
    }

}
