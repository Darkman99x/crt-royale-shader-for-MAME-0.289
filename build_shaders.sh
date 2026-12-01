#!/bin/bash
# Компиляция шейдеров crt-royale для bgfx: Direct3D 11 (dx11), OpenGL (glsl), Vulkan (spirv).
# Запуск из оболочки MSYS2 MinGW64:
#   bash build_shaders.sh /c/mame0289            - собрать всё: dx11, glsl, spirv
#   bash build_shaders.sh /c/mame0289 glsl       - только OpenGL
#   bash build_shaders.sh /c/mame0289 dx11 spirv - несколько нужных
# (где /c/mame0289 - папка с исходниками MAME, в которой уже выполнялся make shaders)
MAME="${1:-/c/mame0289}"
shift
TARGETS="${*:-dx11 glsl spirv}"
HERE="$(cd "$(dirname "$0")" && pwd)"
SHADERC="$(find "$MAME/3rdparty/bgfx/.build" -iname 'shaderc*.exe' 2>/dev/null | head -1)"
if [ -z "$SHADERC" ]; then echo "shaderc.exe не найден в $MAME/3rdparty/bgfx/.build"; exit 1; fi
if [ ! -f "$MAME/3rdparty/bgfx/src/bgfx_shader.sh" ]; then echo "не найден $MAME/3rdparty/bgfx/src/bgfx_shader.sh"; exit 1; fi
echo "shaderc: $SHADERC"
FAILED=""
for TG in $TARGETS; do
  case "$TG" in
    dx11)  PLAT=windows; PV=vs_5_0; PF=ps_5_0; OPT="-O 3";;
    glsl)  PLAT=linux;   PV=120;    PF=120;    OPT="";;
    spirv) PLAT=linux;   PV=spirv;  PF=spirv;  OPT="";;
    *) echo "неизвестная цель: $TG (допустимо: dx11 glsl spirv)"; exit 1;;
  esac
  OUT="$HERE/bin/$TG/chains/crt-royale"
  mkdir -p "$OUT"
  echo "===== $TG ====="
  OK=1
  for f in "$HERE"/shaders_src/vs_*.sc "$HERE"/shaders_src/fs_*.sc; do
    b="$(basename "$f" .sc)"
    case "$b" in vs_*) T=vertex; P=$PV;; *) T=fragment; P=$PF;; esac
    echo "[$TG $b]"
    "$SHADERC" --platform "$PLAT" -p "$P" $OPT --type "$T" -f "$f" -o "$OUT/$b.bin" \
       --varyingdef "$HERE/shaders_src/varying.def.sc" \
       -i "$MAME/3rdparty/bgfx/src" -i "$HERE/shaders_src" || { echo "ОШИБКА: $TG $b"; OK=0; break; }
  done
  if [ $OK = 1 ]; then echo "Готово: $OUT"; else FAILED="$FAILED $TG"; fi
done
if [ -n "$FAILED" ]; then echo "НЕ СОБРАЛОСЬ для:$FAILED"; exit 1; fi
echo "ВСЁ СОБРАНО"
