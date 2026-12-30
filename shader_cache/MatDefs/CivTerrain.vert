uniform mat4 g_WorldViewProjectionMatrix;
uniform mat3 g_NormalMatrix;
in vec3 inPosition;
in vec2 inTexCoord;
in vec3 inNormal;
out vec2 texCoord;
out vec3 worldPos;
out vec3 vNormal;
void main() {
    gl_Position = g_WorldViewProjectionMatrix * vec4(inPosition, 1.0);
    texCoord = inTexCoord;
    worldPos = inPosition;
    vNormal = normalize(g_NormalMatrix * inNormal);
}