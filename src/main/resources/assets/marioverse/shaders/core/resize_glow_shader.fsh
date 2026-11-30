#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;

in vec4 vertexColor;
in vec2 texCoord0;
in vec3 viewPos;
in vec3 viewNormal;

out vec4 fragColor;

void main() {
    vec4 texColor = texture(Sampler0, texCoord0);
    if (texColor.a < 0.1) {
        discard;
    }

    float facing = abs(dot(normalize(viewNormal), normalize(-viewPos)));
    float rim = pow(1.0 - facing, 2.0);
    float strength = vertexColor.a * texColor.a * (0.2 + 0.8 * rim);
    float fogFade = linear_fog_fade(length(viewPos), FogStart, FogEnd);

    fragColor = vec4(vertexColor.rgb * ColorModulator.rgb, strength * ColorModulator.a * fogFade);
}
