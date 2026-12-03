#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;
in ivec2 UV1;
in ivec2 UV2;
in vec3 Normal;

uniform sampler2D Sampler2;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform int FogShape;

out float vertexDistance;
out vec4 lightMapColor;
out vec2 texCoord0;
out vec3 waveNormal;

const float FLAG_LENGTH = 20.0;
const float MAX_AMPLITUDE = 8.0;
const float TWO_PI = 6.28318531;
const float MAX_FOLD = 1.13446401;
const int COLUMNS = 20;

float waveOffset(float dist, float phase) {
    float progress = clamp(dist / FLAG_LENGTH, 0.0, 1.0);
    float envelope = progress * (2.0 - progress);
    return envelope * (sin(dist * 0.45 - phase) + 0.35 * sin(dist * 0.8 - 2.0 * phase + 1.3));
}

float waveAngle(float dist, float phase, float amplitude) {
    float slope = (waveOffset(dist + 0.5, phase) - waveOffset(dist - 0.5, phase)) * amplitude;
    return MAX_FOLD * tanh(slope / MAX_FOLD);
}

void main() {
    float dist = float(UV1.x & 65535) / 1024.0;
    float phase = float(UV1.y & 255) / 256.0 * TWO_PI;
    float amplitude = float((UV1.y >> 8) & 255) / 255.0 * MAX_AMPLITUDE;
    float scale = Color.a * 255.0 / 200.0 / 16.0;

    vec2 bend = vec2(0.0);
    for (int column = 0; column < COLUMNS; column++) {
        float columnLength = clamp(dist - float(column), 0.0, 1.0);
        float columnAngle = waveAngle(float(column) + 0.5, phase, amplitude);
        bend += vec2(cos(columnAngle), sin(columnAngle)) * columnLength;
    }

    vec3 axis = normalize(Normal);
    vec3 flagDirection = normalize(Color.rgb * 2.0 - 1.0);
    vec3 pos = Position + (flagDirection * (bend.x - dist) + axis * bend.y) * scale;
    float angle = waveAngle(dist, phase, amplitude);

    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    vertexDistance = fog_distance(pos, FogShape);
    lightMapColor = texelFetch(Sampler2, UV2 / 16, 0);
    texCoord0 = UV0;
    waveNormal = axis * cos(angle) - flagDirection * sin(angle);
}
