// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p10_video_uv, v_p10_scanline_tex_uv, v_p10_halation_tex_uv, v_p10_brightpass_tex_uv, v_p10_bloom_tex_uv, v_p10_bloom_dxdy, v_p10_bloom_sigma_runtime
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_diffusion_weight;
uniform vec4 rp_levels_contrast;
uniform vec4 rp_mask_type;
SAMPLER2D(Source, 0);
SAMPLER2D(HALATION_BLUR, 1);
SAMPLER2D(BRIGHTPASS, 2);
SAMPLER2D(MASKED_SCANLINES, 3);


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


#define levels_autodim_temp (0.5)
#define mask_triad_size_desired_static (24.0 / 8.0)
#define mask_grille15_avg_color (53.0/255.0)
#define mask_slot_avg_color (46.0/255.0)
#define mask_shadow_avg_color (41.0/255.0)
#define mask_grille_avg_color (mask_grille15_avg_color)
#define ntsc_gamma (2.2)
#define assume_opaque_alpha (false)
#define linearize_input (true)
#define gamma_encode_output (true)
#define blur17_std_dev (3.45535583496)
#define bloom_diff_thresh (1.0/256.0)
float get_mask_amplify()
{
    float mask_grille_amplify = 1.0/mask_grille_avg_color;
    float mask_slot_amplify = 1.0/mask_slot_avg_color;
    float mask_shadow_amplify = 1.0/mask_shadow_avg_color;
    return rp_mask_type.x < 0.5 ? mask_grille_amplify :
        rp_mask_type.x < 1.5 ? mask_slot_amplify :
        mask_shadow_amplify;
}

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

float get_fast_gaussian_weight_sum_inv( float sigma)
{
    return min(exp(exp(0.348348412457428/
        (sigma - 0.0860587260734721))), 0.399334576340352/sigma);
}

vec3 tex2Dblur17fast( sampler2D tex, vec2 tex_uv,
    vec2 dxdy, float sigma)
{
    float denom_inv = 0.5/(sigma*sigma);
    float w0 = 1.0;
    float w1 = exp(-1.0 * denom_inv);
    float w2 = exp(-4.0 * denom_inv);
    float w3 = exp(-9.0 * denom_inv);
    float w4 = exp(-16.0 * denom_inv);
    float w5 = exp(-25.0 * denom_inv);
    float w6 = exp(-36.0 * denom_inv);
    float w7 = exp(-49.0 * denom_inv);
    float w8 = exp(-64.0 * denom_inv);
    float weight_sum_inv = get_fast_gaussian_weight_sum_inv(sigma);
    float w1_2 = w1 + w2;
    float w3_4 = w3 + w4;
    float w5_6 = w5 + w6;
    float w7_8 = w7 + w8;
    float w1_2_ratio = w2/w1_2;
    float w3_4_ratio = w4/w3_4;
    float w5_6_ratio = w6/w5_6;
    float w7_8_ratio = w8/w7_8;
    vec3 sum = vec3(0.0,0.0,0.0);
    sum += w7_8 * tex2D_linearize(tex, tex_uv - (7.0 + w7_8_ratio) * dxdy).rgb;
    sum += w5_6 * tex2D_linearize(tex, tex_uv - (5.0 + w5_6_ratio) * dxdy).rgb;
    sum += w3_4 * tex2D_linearize(tex, tex_uv - (3.0 + w3_4_ratio) * dxdy).rgb;
    sum += w1_2 * tex2D_linearize(tex, tex_uv - (1.0 + w1_2_ratio) * dxdy).rgb;
    sum += w0 * tex2D_linearize(tex, tex_uv).rgb;
    sum += w1_2 * tex2D_linearize(tex, tex_uv + (1.0 + w1_2_ratio) * dxdy).rgb;
    sum += w3_4 * tex2D_linearize(tex, tex_uv + (3.0 + w3_4_ratio) * dxdy).rgb;
    sum += w5_6 * tex2D_linearize(tex, tex_uv + (5.0 + w5_6_ratio) * dxdy).rgb;
    sum += w7_8 * tex2D_linearize(tex, tex_uv + (7.0 + w7_8_ratio) * dxdy).rgb;
    return sum * weight_sum_inv;
}

vec3 tex2Dblur17fast( sampler2D tex, vec2 tex_uv,
    vec2 dxdy)
{
    return tex2Dblur17fast(tex, tex_uv, dxdy, blur17_std_dev);
}

float get_min_sigma_to_blur_triad( float triad_size,
    float thresh)
{
    return -0.05168 + 0.6113*triad_size -
        1.122*triad_size*sqrt(0.000416 + thresh);
}

vec3 tex2DblurNfast( sampler2D rp_tex, vec2 tex_uv,
    vec2 dxdy, float sigma)
{
            return tex2Dblur17fast(rp_tex, tex_uv, dxdy, sigma);
}

float get_final_bloom_sigma( float bloom_sigma_runtime)
{
    float bloom_sigma_optimistic = get_min_sigma_to_blur_triad(
        mask_triad_size_desired_static, bloom_diff_thresh);
        return bloom_sigma_runtime;
}

void main()
{    vec2 video_uv = v_p10_video_uv;
    vec2 scanline_tex_uv = v_p10_scanline_tex_uv;
    vec2 halation_tex_uv = v_p10_halation_tex_uv;
    vec2 brightpass_tex_uv = v_p10_brightpass_tex_uv;
    vec2 bloom_tex_uv = v_p10_bloom_tex_uv;
    vec2 bloom_dxdy = v_p10_bloom_dxdy;
    float bloom_sigma_runtime = v_p10_bloom_sigma_runtime;

    float bloom_sigma = get_final_bloom_sigma(bloom_sigma_runtime);
    vec3 blurred_brightpass = tex2DblurNfast(Source,
        bloom_tex_uv, bloom_dxdy, bloom_sigma);
    vec3 intensity_dim =
        tex2D_linearize(MASKED_SCANLINES, scanline_tex_uv).rgb;
    float auto_dim_factor = levels_autodim_temp;
    float undim_factor = 1.0/auto_dim_factor;
    float mask_amplify = get_mask_amplify();
    vec3 brightpass = tex2D_linearize(BRIGHTPASS,
        brightpass_tex_uv).rgb;
    vec3 dimpass = intensity_dim - brightpass;
    vec3 phosphor_bloom = (dimpass + blurred_brightpass) *
        mask_amplify * undim_factor * rp_levels_contrast.x;
    vec3 diffusion_color = rp_levels_contrast.x * tex2D_linearize(
        HALATION_BLUR, halation_tex_uv).rgb;
    vec3 final_bloom = mix(phosphor_bloom,diffusion_color,rp_diffusion_weight.x);
    FragColor = encode_output(vec4(final_bloom, 1.0));
}

