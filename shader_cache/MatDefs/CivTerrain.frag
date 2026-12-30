uniform sampler2D m_AlphaMap;
uniform sampler2D m_AlphaMap_1;
uniform sampler2D m_DiffuseMap;
uniform sampler2D m_DiffuseMap_1;
uniform sampler2D m_DiffuseMap_2;
uniform sampler2D m_DiffuseMap_3;
uniform sampler2D m_DiffuseMap_4;
uniform sampler2D m_DiffuseMap_5;
uniform sampler2D m_DiffuseMap_6;
uniform sampler2D m_DiffuseMap_7;
uniform sampler2D m_DetailLand;
uniform sampler2D m_DetailWater;
uniform sampler2D m_DetailPeak;
uniform float m_TileScale;
uniform float m_DetailScale;
in vec2 texCoord;
in vec3 worldPos;
in vec3 vNormal;
out vec4 fragColor;

vec4 sampleCleanGrid(sampler2D tex, vec2 worldUv) {
    vec2 cell = fract(worldUv);
    vec2 safeUv = cell * 0.88 + 0.06;
    return textureGrad(tex, safeUv, dFdx(worldUv) * 0.88, dFdy(worldUv) * 0.88);
}

float hash21(vec2 p) {
    p = fract(p * vec2(127.1, 311.7));
    p += dot(p, p + 34.5);
    return fract(p.x * p.y);
}

float noise2(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash21(i), hash21(i + vec2(1.0, 0.0)), f.x),
               mix(hash21(i + vec2(0.0, 1.0)), hash21(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float s = 0.0, a = 0.5;
    for (int i = 0; i < 4; i++) {
        s += a * noise2(p);
        p = p * 2.03 + vec2(13.7, 29.3);
        a *= 0.5;
    }
    return s;
}

void main() {
    vec4 a0 = texture(m_AlphaMap, texCoord);
    vec4 a1 = texture(m_AlphaMap_1, texCoord);
    vec2 wUv = worldPos.xz / m_TileScale;

    float nMacro = fbm(worldPos.xz * 0.032);
    float nMid   = fbm(worldPos.xz * 0.13);
    float nMicro = fbm(worldPos.xz * 0.42);

    // 1. Uscat real din *GRIDS.dds + variatie verde-oliv / auriu-cald
    vec3 grassTex  = sampleCleanGrid(m_DiffuseMap, wUv).rgb;
    vec3 plainsTex = sampleCleanGrid(m_DiffuseMap_1, wUv).rgb;
    vec3 desertTex = sampleCleanGrid(m_DiffuseMap_2, wUv).rgb;
    vec3 hillTex   = sampleCleanGrid(m_DiffuseMap_5, wUv).rgb;
    vec3 peakTex   = sampleCleanGrid(m_DiffuseMap_6, wUv).rgb;
    vec3 marshTex  = sampleCleanGrid(m_DiffuseMap_7, wUv).rgb;

    vec3 warmGold  = vec3(0.74, 0.64, 0.25);
    vec3 deepOlive = vec3(0.22, 0.35, 0.12);
    grassTex  = mix(grassTex, mix(deepOlive, warmGold, nMacro), 0.38);
    plainsTex = mix(plainsTex, warmGold, 0.32 + nMacro * 0.24);

    float dLand1 = texture(m_DetailLand, worldPos.xz / (m_DetailScale * 0.52)).r;
    float dLand2 = texture(m_DetailLand, worldPos.xz / (m_DetailScale * 1.60) + vec2(0.41, 0.73)).r;
    float dPeak  = texture(m_DetailPeak, worldPos.xz / (m_DetailScale * 0.48)).r;

    vec3 landCol = grassTex * a0.r + plainsTex * a0.g + desertTex * a0.b
                 + hillTex * a1.g + peakTex * a1.b + marshTex * a1.a;
    float peakMask = clamp(a1.b, 0.0, 1.0);
    float landGrain = mix(dLand1 * 0.60 + dLand2 * 0.40, dPeak, peakMask);
    landCol *= (0.34 + landGrain * 1.36);

    // 2. Plaja nisipoasa organica pe partea de uscat
    float waterWeight = clamp(a0.a + a1.r, 0.0, 1.0);
    float noisyWater = clamp(waterWeight + (nMid - 0.5) * 0.22 + (nMicro - 0.5) * 0.10, 0.0, 1.0);
    float beachMask = smoothstep(0.18, 0.48, noisyWater) * smoothstep(0.68, 0.46, noisyWater);
    vec3 beachSand = vec3(0.76, 0.69, 0.40) * (0.62 + dLand1 * 0.75);
    landCol = mix(landCol, beachSand, beachMask * 0.82);

    // 3. Mare reala teal-slate cu valuri contrastante + clustere de corali albastru-turcoaz
    float wWave1 = texture(m_DetailWater, worldPos.xz / (m_DetailScale * 0.36)).r;
    float wWave2 = texture(m_DiffuseMap_3, worldPos.xz / (m_DetailScale * 0.92) + vec2(0.19, 0.53)).r;
    float waves  = smoothstep(0.15, 0.85, wWave1 * 0.58 + wWave2 * 0.42);

    float shallowMask = clamp(a0.a / max(waterWeight, 0.001), 0.0, 1.0);
    float coralPatch  = smoothstep(0.38, 0.62, nMid) * smoothstep(0.28, 0.66, nMicro) * shallowMask;

    vec3 deepOcean  = vec3(0.08, 0.17, 0.23);
    vec3 coastalSea = vec3(0.13, 0.29, 0.34);
    vec3 coralBlue  = vec3(0.10, 0.52, 0.78);
    vec3 coralTurq  = vec3(0.18, 0.78, 0.82);
    vec3 coralCol   = mix(coralBlue, coralTurq, smoothstep(0.35, 0.75, nMicro));

    vec3 waterCol = mix(deepOcean, coastalSea, shallowMask * 0.85);
    waterCol      = mix(waterCol, coralCol, clamp(coralPatch * 1.15, 0.0, 0.95));
    waterCol     *= (0.30 + waves * 1.48);

    // 4. Spuma alba fina pe linia apei
    float surfMask = smoothstep(0.45, 0.51, noisyWater) * smoothstep(0.58, 0.51, noisyWater);
    surfMask *= smoothstep(0.38, 0.75, nMicro);
    waterCol = mix(waterCol, vec3(0.84, 0.93, 0.95), clamp(surfMask * 0.72, 0.0, 0.72));

    vec3 finalRgb = mix(landCol, waterCol, smoothstep(0.44, 0.56, noisyWater));
    float light = clamp(dot(normalize(vNormal), normalize(vec3(0.35, 0.88, 0.28))), 0.62, 1.15);
    fragColor = vec4(finalRgb * light, 1.0);
}