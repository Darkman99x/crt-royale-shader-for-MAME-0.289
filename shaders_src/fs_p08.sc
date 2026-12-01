// crt-royale for MAME bgfx -- generated from the libretro slang version
// original (c) 2014 TroggleMonkey, GPL v2 or later
$input v_p08_scanline_tex_uv, v_p08_blur3x3_tex_uv, v_p08_bloom_sigma_runtime
#include "common.sh"

#define FragColor gl_FragColor

uniform vec4 rp_bloom_excess;
uniform vec4 rp_bloom_underestimate_levels;
uniform vec4 rp_levels_contrast;
uniform vec4 rp_mask_type;
SAMPLER2D(MASKED_SCANLINES, 0);
SAMPLER2D(BLOOM_APPROX, 1);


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

float get_min_sigma_to_blur_triad( float triad_size,
    float thresh)
{
    return -0.05168 + 0.6113*triad_size -
        1.122*triad_size*sqrt(0.000416 + thresh);
}

float get_center_weight( float sigma)
{
        return get_fast_gaussian_weight_sum_inv(sigma);
}

float get_final_bloom_sigma( float bloom_sigma_runtime)
{
    float bloom_sigma_optimistic = get_min_sigma_to_blur_triad(
        mask_triad_size_desired_static, bloom_diff_thresh);
        return bloom_sigma_runtime;
}

void main()
{    vec2 scanline_tex_uv = v_p08_scanline_tex_uv;
    vec2 blur3x3_tex_uv = v_p08_blur3x3_tex_uv;
    float bloom_sigma_runtime = v_p08_bloom_sigma_runtime;

    vec3 intensity_dim =
        tex2D_linearize(MASKED_SCANLINES, scanline_tex_uv).rgb;
    float auto_dim_factor = levels_autodim_temp;
    float undim_factor = 1.0/auto_dim_factor;
    float mask_amplify = get_mask_amplify();
    vec3 intensity = intensity_dim * undim_factor * mask_amplify *
        rp_levels_contrast.x;
    vec3 phosphor_blur_approx = rp_levels_contrast.x * tex2D_linearize(
        BLOOM_APPROX, blur3x3_tex_uv).rgb;
    float bloom_sigma = get_final_bloom_sigma(bloom_sigma_runtime);
    float center_weight = get_center_weight(bloom_sigma);
    vec3 max_area_contribution_approx =
        max(vec3(0.0, 0.0, 0.0), phosphor_blur_approx - center_weight * intensity);
    vec3 area_contrib_underestimate =
        rp_bloom_underestimate_levels.x * max_area_contribution_approx;
    vec3 intensity_underestimate =
        rp_bloom_underestimate_levels.x * intensity;
        vec3 blur_ratio_temp =
            ((vec3(1.0, 1.0, 1.0) - area_contrib_underestimate) /
            intensity_underestimate - vec3(1.0, 1.0, 1.0)) / (center_weight - 1.0);
    vec3 blur_ratio = clamp(blur_ratio_temp, 0.0, 1.0);
    vec3 brightpass = intensity_dim *
        mix(blur_ratio,vec3(1.0, 1.0, 1.0),rp_bloom_excess.x);
    FragColor = encode_output(vec4(brightpass, 1.0));
}

