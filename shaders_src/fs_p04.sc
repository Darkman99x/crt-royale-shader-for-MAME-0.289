// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p04_tex_uv, v_p04_blur_dxdy
#include "common.sh"

#define FragColor gl_FragColor

SAMPLER2D(Source, 0);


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


#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
#define blur9_std_dev (1.7533203125)
float get_intermediate_gamma() { return ntsc_gamma; }

float get_pass_input_gamma() { return get_intermediate_gamma(); }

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

vec3 tex2Dblur9fast( sampler2D tex, vec2 tex_uv,
    vec2 dxdy, float sigma)
{
    float denom_inv = 0.5/(sigma*sigma);
    float w0 = 1.0;
    float w1 = exp(-1.0 * denom_inv);
    float w2 = exp(-4.0 * denom_inv);
    float w3 = exp(-9.0 * denom_inv);
    float w4 = exp(-16.0 * denom_inv);
    float weight_sum_inv = 1.0 / (w0 + 2.0 * (w1 + w2 + w3 + w4));
    float w12 = w1 + w2;
    float w34 = w3 + w4;
    float w12_ratio = w2/w12;
    float w34_ratio = w4/w34;
    vec3 sum = vec3(0.0,0.0,0.0);
    sum += w34 * tex2D_linearize(tex, tex_uv - (3.0 + w34_ratio) * dxdy).rgb;
    sum += w12 * tex2D_linearize(tex, tex_uv - (1.0 + w12_ratio) * dxdy).rgb;
    sum += w0 * tex2D_linearize(tex, tex_uv).rgb;
    sum += w12 * tex2D_linearize(tex, tex_uv + (1.0 + w12_ratio) * dxdy).rgb;
    sum += w34 * tex2D_linearize(tex, tex_uv + (3.0 + w34_ratio) * dxdy).rgb;
    return sum * weight_sum_inv;
}

vec3 tex2Dblur9fast( sampler2D tex, vec2 tex_uv,
    vec2 dxdy)
{
    return tex2Dblur9fast(tex, tex_uv, dxdy, blur9_std_dev);
}

void main()
{    vec2 tex_uv = v_p04_tex_uv;
    vec2 blur_dxdy = v_p04_blur_dxdy;

 vec3 color = tex2Dblur9fast(Source, tex_uv, blur_dxdy);
   FragColor = encode_output(vec4(color, 1.0));
}

