CRT-ROYALE для MAME (bgfx) - порт, проверяется поэтапно
=========================================================
Порт шейдера crt-royale (TroggleMonkey, версия libretro slang) в цепочку bgfx.
46 параметров RetroArch стали слайдерами (имена, значения по умолчанию, диапазоны - из
bind-shader-params.h). Проходов 12, как в crt-royale.slangp.

СОДЕРЖИМОЕ
  build_shaders.sh                     скрипт компиляции шейдеров: dx11 (Direct3D 11), glsl (OpenGL), spirv (Vulkan)
  shaders_src/                         исходники шейдеров .sc (в исходники MAME копировать НЕ нужно)
  bgfx/chains/crt-royale.json                    только crt-royale (12 проходов, 46 параметров)
  bgfx/chains/crt-royale_xbr-lv2-multipass.json  xBR-lv2 multipass, затем crt-royale (15 проходов,
                                                 параметры xBR - в самом низу списка)
  bgfx/chains/xbr-lv2-multipass_test.json        только xBR (чтобы проверить его отдельно)
  bgfx/effects/crt-royale/p00..p11.json, x00..x02.json  описание каждого прохода (p - crt-royale, x - xBR)

КОМПИЛЯЦИЯ
1. Папку crt-royale из src/osd/modules/render/bgfx/shaders/chains/ в исходниках MAME удалите
   (если она там осталась): иначе "make shaders" будет пытаться собрать её для dx9 и падать.
2. Распакуйте архив в C:\crt-royale (с заменой файлов).
3. В оболочке MSYS2 MinGW64:
      cd /c/crt-royale
      bash build_shaders.sh /c/mame0289            (всё: dx11, OpenGL, Vulkan)
   или только нужное:
      bash build_shaders.sh /c/mame0289 glsl       (только OpenGL)
      bash build_shaders.sh /c/mame0289 spirv      (только Vulkan)
      bash build_shaders.sh /c/mame0289 dx11       (только Direct3D 11)
   Готовые файлы появятся в  bin/dx11, bin/glsl, bin/spirv  (внутри chains/crt-royale/*.bin)

УСТАНОВКА В MAME
1. Файлы .bin копируйте в папку, соответствующую режиму, в котором будете запускать MAME:
     bin\dx11\chains\crt-royale\*.bin   ->  Mame\bgfx\shaders\dx11\chains\crt-royale\    (-bgfx_backend d3d11)
     bin\glsl\chains\crt-royale\*.bin   ->  Mame\bgfx\shaders\glsl\chains\crt-royale\    (-bgfx_backend opengl)
     bin\spirv\chains\crt-royale\*.bin  ->  Mame\bgfx\shaders\spirv\chains\crt-royale\   (-bgfx_backend vulkan)
   Файлы json и PNG-маски одни и те же для всех режимов.
2. bgfx\chains\*.json (все три файла)  ->  Mame\bgfx\chains\
3. bgfx\effects\crt-royale\          ->  Mame\bgfx\effects\crt-royale\
4. 6 PNG-масок из RetroArch (shaders_slang\crt\shaders\crt-royale\) ->  Mame\artwork\bgfx\chains\crt-royale\ :
   (MAME ищет картинки в папке artwork. Проверка: найдите в папке MAME файл aperture_1_2_bgr.png -
   рядом с ним лежат картинки crt-geom; кладите наши в такую же папку ...\bgfx\chains\crt-royale\)
     TileableLinearApertureGrille15Wide8And5d5Spacing.png
     TileableLinearApertureGrille15Wide8And5d5SpacingResizeTo64.png
     TileableLinearSlotMaskTall15Wide9And4d5Horizontal9d14VerticalSpacing.png
     TileableLinearSlotMaskTall15Wide9And4d5Horizontal9d14VerticalSpacingResizeTo64.png
     TileableLinearShadowMaskEDP.png
     TileableLinearShadowMaskEDPResizeTo64.png
5. Запуск:  mame.exe <игра> -video bgfx -bgfx_backend d3d11|opengl|vulkan -bgfx_screen_chains crt-royale_xbr-lv2-multipass
   (только crt-royale: ... -bgfx_screen_chains crt-royale ; только xBR: ... xbr-lv2-multipass_test)

ОТЛИЧИЯ ОТ RETROARCH (ограничения bgfx в MAME)
- Цели рендера в MAME задаются только как "guest" или "native" (размер окна) с целым множителем.
  Поэтому bloom-approx считается в размере исходной картинки (в оригинале 320x240), а проходы
  mask-resize идут в целях размера окна (в оригинале 64 px и 1/16 окна), то есть тяжелее.
- Промежуточные буферы 8-битные, без sRGB, поэтому включён режим GAMMA_ENCODE_EVERY_FBO.
- В финальном проходе нет mipmap входной текстуры, у больших масок нет mipmap.
- FrameCount заменён счётчиком кадров с периодом 2.
- Слайдеры aa_subpixel_r_offset_x/y_runtime есть, но, как и в RetroArch по умолчанию, ни на что не влияют.

ЦЕПОЧКА С xBR (как в RetroArch)
- Порядок: xBR копирует кадр, ищет границы, интерполирует до размера окна; результат идёт на вход crt-royale.
- Так как crt-royale получает уже увеличенную картинку, строки развёртки он считает относительно
  разрешения окна, а не исходной игры (в RetroArch в такой цепочке точно так же).
- Оба xBR-прохода работают в размере игры без сглаживания, последний - в размере окна.

ПРЕДПОЛОЖЕНИЯ, КОТОРЫЕ НУЖНО ПРОВЕРИТЬ
- Размер выходной цели берётся из u_inv_view_dims, размер исходного кадра из u_source_dims,
  размеры входных текстур из u_tex_sizeN.

Оригинальный шейдер: (c) 2014 TroggleMonkey, GPL v2 или новее.


<h2 align="center">Screenshots</h2>

<h3 align="center">Configuration</h3>
<table>
  <tr>
    <td width="33%"><img src="screenshots/config-1.png" width="100%"></td>
    <td width="33%"><img src="screenshots/config-2.png" width="100%"></td>
    <td width="33%"><img src="screenshots/config-3.png" width="100%"></td>
  </tr>
</table>

<h3 align="center">Mortal Kombat 3</h3>
<table>
  <tr>
    <td width="33%"><img src="screenshots/game-mk-1.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-mk-2.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-mk-3.png" width="100%"></td>
  </tr>
  <tr>
    <td width="33%"><img src="screenshots/game-mk-4.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-mk-5.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-mk-6.png" width="100%"></td>
  </tr>
</table>

<h3 align="center">Street Fighter</h3>
<table>
  <tr>
    <td width="33%"><img src="screenshots/game-sf-1.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-sf-2.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-sf-3.png" width="100%"></td>
  </tr>
  <tr>
    <td width="33%"><img src="screenshots/game-sf-4.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-sf-5.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-sf-6.png" width="100%"></td>
  </tr>
</table>

<h3 align="center">WWF</h3>
<table>
  <tr>
    <td width="33%"><img src="screenshots/game-wwf-1.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-wwf-2.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-wwf-3.png" width="100%"></td>
  </tr>
  <tr>
    <td width="33%"><img src="screenshots/game-wwf-4.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-wwf-5.png" width="100%"></td>
    <td width="33%"><img src="screenshots/game-wwf-6.png" width="100%"></td>
  </tr>
</table>

