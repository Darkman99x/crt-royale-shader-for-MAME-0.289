// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p00_tex_uv, v_p00_uv_step, v_p00_interlaced
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_crt_gamma;
uniform vec4 rp_interlace_bff;
uniform vec4 rp_interlace_detect_toggle;
uniform vec4 rp_frame;
uniform vec4 u_tex_size0;
SAMPLER2D(Source, 0);

#define RP_SourceSize vec4(u_tex_size0.xy, 1.0/u_tex_size0.xy)

// ---- crt-royale helper shims for bgfx ----
#if BGFX_SHADER_LANGUAGE_GLSL
#define RP_STATIC
#else
#define RP_STATIC static
#endif
vec2 rp_v2(float x){ return vec2(x, x); }
vec2 rp_v2(vec2 x){ return x; }
vec3 rp_v3(float x){ return vec3(x, x, x); }
vec3 rp_v3(vec3 x){ return x; }
vec4 rp_v4(float x){ return vec4(x, x, x, x); }
vec4 rp_v4(vec4 x){ return x; }
#if !BGFX_SHADER_LANGUAGE_GLSL
float rp_round(float x){ return round(x); }
vec2  rp_round(vec2 x) { return round(x); }
vec3  rp_round(vec3 x) { return round(x); }
vec4  rp_round(vec4 x) { return round(x); }
float rp_modf(float x, out float ip){ return modf(x, ip); }
#else
float rp_round(float x){ return floor(x + 0.5); }
vec2  rp_round(vec2 x) { return floor(x + vec2(0.5, 0.5)); }
vec3  rp_round(vec3 x) { return floor(x + vec3(0.5, 0.5, 0.5)); }
vec4  rp_round(vec4 x) { return floor(x + vec4(0.5, 0.5, 0.5, 0.5)); }
float rp_modf(float x, out float ip){ ip = (x < 0.0) ? ceil(x) : floor(x); return x - ip; }
#endif
float rp_pow(float a, float b){ return pow(a, b); }
vec2  rp_pow(vec2 a, vec2 b){ return pow(a, b); }
vec2  rp_pow(vec2 a, float b){ return pow(a, vec2(b, b)); }
vec3  rp_pow(vec3 a, vec3 b){ return pow(a, b); }
vec3  rp_pow(vec3 a, float b){ return pow(a, vec3(b, b, b)); }
vec4  rp_pow(vec4 a, vec4 b){ return pow(a, b); }
vec4  rp_pow(vec4 a, float b){ return pow(a, vec4(b, b, b, b)); }
float rsq(float x){ return 1.0/sqrt(x); }
vec2  rsq(vec2 x) { return vec2(1.0,1.0)/sqrt(x); }
vec3  rsq(vec3 x) { return vec3(1.0,1.0,1.0)/sqrt(x); }
vec4  rsq(vec4 x) { return vec4(1.0,1.0,1.0,1.0)/sqrt(x); }


#define under_half (0.4995)
#define interlace_detect (bool(rp_interlace_detect_toggle.x))
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
float get_crt_gamma() { return rp_crt_gamma.x; }

float get_intermediate_gamma() { return ntsc_gamma; }

float get_input_gamma() { return get_crt_gamma(); }

float get_pass_input_gamma() { return get_input_gamma(); }

float get_pass_output_gamma() { return get_intermediate_gamma(); }

vec4 encode_output( vec4 color)
{
    if(gamma_encode_output)
    {
        if(assume_opaque_alpha)
        {
            return vec4(rp_pow(color.rgb, rp_v3(1.0/get_pass_output_gamma())), 1.0);
        }
        else
        {
            return vec4(rp_pow(color.rgb, rp_v3(1.0/get_pass_output_gamma())), color.a);
        }
    }
    else
    {
        return color;
    }
}

vec4 decode_input( vec4 color)
{
    if(linearize_input)
    {
        if(assume_opaque_alpha)
        {
            return vec4(rp_pow(color.rgb, rp_v3(get_pass_input_gamma())), 1.0);
        }
        else
        {
            return vec4(rp_pow(color.rgb, rp_v3(get_pass_input_gamma())), color.a);
        }
    }
    else
    {
        return color;
    }
}

vec4 tex2D_linearize( sampler2D tex, vec2 tex_coords)
{ return decode_input(texture2DLod(tex, tex_coords, 0.0)); }

vec4 tex2D_linearize( sampler2D tex, vec3 tex_coords)
{ return decode_input(texture2DLod(tex, tex_coords.xy, 0.0)); }

vec4 tex2D_linearize( sampler2D tex, vec2 tex_coords, int texel_off)
{ return decode_input(texture2DLod(tex, tex_coords, texel_off)); }

vec4 tex2D_linearize( sampler2D tex, vec3 tex_coords, int texel_off)
{ return decode_input(texture2DLod(tex, tex_coords.xy, texel_off)); }

void main()
{    vec2 tex_uv = v_p00_tex_uv;
    vec2 uv_step = v_p00_uv_step;
    float interlaced = v_p00_interlaced;

    if(bool(interlace_detect))
    {
        vec2 v_step = vec2(0.0, uv_step.y);
        vec3 curr_line = tex2D_linearize(
            Source, tex_uv).rgb;
        vec3 last_line = tex2D_linearize(
            Source, tex_uv - v_step).rgb;
        vec3 next_line = tex2D_linearize(
            Source, tex_uv + v_step).rgb;
        vec3 interpolated_line = 0.5 * (last_line + next_line);
        float modulus = interlaced + 1.0;
        float field_offset =
            mod(rp_frame.x + rp_interlace_bff.x,modulus);
        float curr_line_texel = tex_uv.y * RP_SourceSize.xy.y;
        float line_num_last = floor(curr_line_texel - under_half);
        float wrong_field = mod(line_num_last + field_offset,modulus);
        vec3 color = mix(curr_line,interpolated_line,wrong_field);
        FragColor = encode_output(vec4(color, 1.0));
    }
    else
    {
        FragColor = encode_output(tex2D_linearize(Source, tex_uv));
    }
}

