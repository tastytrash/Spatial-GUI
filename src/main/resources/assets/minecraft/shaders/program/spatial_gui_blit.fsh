//? if >=26.3 {
//#version 450
//?} else if >1.21.1 {
#version 330
//?} else {
//#version 150
//?}

//? if >1.21.1 {
uniform sampler2D InSampler;
//?} else {
//uniform sampler2D DiffuseSampler;
//?}

//? if >=26.3 {
//layout(location = 0) in vec2 texCoord;
//layout(location = 0) out vec4 fragColor;
//?} else {
in vec2 texCoord;
out vec4 fragColor;
//?}

void main() {
    //? if >1.21.1 {
    fragColor = texture(InSampler, texCoord);
    //?} else {
    //fragColor = texture(DiffuseSampler, texCoord);
    //?}
}
