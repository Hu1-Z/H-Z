#version 330
#extension GL_ARB_separate_shader_objects : require

layout(location = 0) in vec3 Position;

//#if MC>=12106
//#if MC>=260300
//$$ #include <minecraft:projection.glsl>
//#elseif MC>=12106
//$$ #moj_import <minecraft:projection.glsl>
//#endif
//$$ layout(std140) uniform InOutSize {
//$$     vec2 InSize;
//$$     vec2 OutSize;
//$$ };
//#else
uniform mat4 ProjMat;
uniform vec2 InSize;
uniform vec2 OutSize;
//#endif

layout(location = 0) out vec2 texCoord;
layout(location = 1) out vec2 oneTexel;

void main(){
    vec4 outPos = ProjMat * vec4(Position.xy, 0.0, 1.0);
    gl_Position = vec4(outPos.xy, 0.2, 1.0);

    oneTexel = 1.0 / InSize;
    texCoord = vec2(Position.x, OutSize.y - Position.y) / OutSize;
}
