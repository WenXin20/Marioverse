#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float GameTime;
uniform float FogStart;
uniform float FogEnd;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;
in vec2 glowPos;
in float glowHeight;
flat in float glowSeed;

out vec4 fragColor;

const float TWO_PI = 6.28318531;
const float MIN_REACH = 0.7;
const float MAX_REACH = 1.0;
const float FADE_POWER = 1.8;

float wave(float angle, float lobes, float cyclesPerDay, float seedOffset) {
    return sin(angle * lobes + (GameTime * cyclesPerDay + glowSeed * seedOffset) * TWO_PI);
}

void main() {
    vec4 texColor = texture(Sampler0, texCoord0);
    float angle = atan(glowPos.y, glowPos.x);

    float unevenness = 0.4 * wave(angle, 2.0, 80.0, 1.0)
            + 0.35 * wave(angle, -3.0, 110.0, 3.0)
            + 0.25 * wave(angle, 5.0, 150.0, 7.0);
    float reach = mix(MIN_REACH, MAX_REACH, 0.5 + 0.5 * unevenness);
    float fade = pow(clamp(1.0 - glowHeight / reach, 0.0, 1.0), FADE_POWER);

    float brightness = 1.0 + 0.15 * wave(0.0, 0.0, 240.0, 1.0) + 0.15 * unevenness;
    float alpha = texColor.a * fade * ColorModulator.a * linear_fog_fade(vertexDistance, FogStart, FogEnd);
    float glow = vertexColor.a * 1.3 * brightness;
    fragColor = vec4(texColor.rgb * vertexColor.rgb * ColorModulator.rgb * alpha * (1.0 + glow), alpha);
}
