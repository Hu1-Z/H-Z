#version 330
#extension GL_ARB_separate_shader_objects : require

uniform sampler2D Sampler0;

//#if MC>=260300
//$$ #include <minecraft:dynamictransforms.glsl>
//#elseif MC>=12106
//$$ #moj_import <minecraft:dynamictransforms.glsl>
//#else
uniform vec4 ColorModulator;
//#endif

layout(location = 0) in vec4 vertexColor;
layout(location = 1) in vec2 texCoord0;

layout(location = 0) out vec4 fragColor;

void main() {
    vec4 color = texture(Sampler0, texCoord0) * vertexColor;
    if (color.a < 0.1) {
        discard;
    }
    fragColor = color * ColorModulator;
}
