#version 150

uniform sampler2D Sampler0;

in vec2 texCoord0;
in vec4 vertexColor;

out vec4 fragColor;

// Los colores ya vienen multiplicados por su opacidad. El de Minecraft descarta lo que tiene poca, y aquí es justo lo que brilla.
void main() {
    fragColor = texture(Sampler0, texCoord0) * vertexColor;
}
