#!/bin/bash
# Добавляет твою постройку (файл .nbt из блока структур Minecraft) в мод.
# Использование:
#   ./add_structure.sh ИМЯ ПУТЬ_К_NBT [РАССТОЯНИЕ] [ЗАГЛУБЛЕНИЕ]
# Пример:
#   ./add_structure.sh my_base ~/Desktop/my_base.nbt 32 1
# ИМЯ: только маленькие латинские буквы, цифры и _
# РАССТОЯНИЕ: средний шаг между постройками в чанках (по умолчанию 32, чем больше число, тем реже)
# ЗАГЛУБЛЕНИЕ: на сколько блоков вкопать постройку в землю (по умолчанию 0)
set -e
NAME="$1"
NBT="$2"
SPACING="${3:-32}"
SINK="${4:-0}"

if [ -z "$NAME" ] || [ -z "$NBT" ] || [ ! -f "$NBT" ]; then
  echo "Использование: ./add_structure.sh ИМЯ ПУТЬ_К_NBT [РАССТОЯНИЕ] [ЗАГЛУБЛЕНИЕ]"
  echo "Файл .nbt не найден или не указан."
  exit 1
fi
if ! [[ "$NAME" =~ ^[a-z0-9_]+$ ]]; then
  echo "Имя должно состоять только из маленьких латинских букв, цифр и _"
  exit 1
fi
if [ ! -d src/main/resources/data/spacefrontier ]; then
  echo "Запусти скрипт из папки spacefrontier (где лежит gradlew)."
  exit 1
fi

SEPARATION=$((SPACING / 4))
if [ "$SEPARATION" -lt 1 ]; then SEPARATION=1; fi
SALT=$(( (RANDOM * 32768 + RANDOM) % 2000000000 + 1 ))
RES="src/main/resources/data/spacefrontier"

mkdir -p "$RES/structure" "$RES/worldgen/template_pool" "$RES/worldgen/structure" \
         "$RES/worldgen/structure_set" "$RES/tags/worldgen/biome"

cp "$NBT" "$RES/structure/$NAME.nbt"

cat > "$RES/worldgen/template_pool/$NAME.json" <<JSON
{
  "fallback": "minecraft:empty",
  "elements": [
    {
      "weight": 1,
      "element": {
        "element_type": "minecraft:single_pool_element",
        "location": "spacefrontier:$NAME",
        "projection": "rigid",
        "processors": "minecraft:empty"
      }
    }
  ]
}
JSON

cat > "$RES/worldgen/structure/$NAME.json" <<JSON
{
  "type": "minecraft:jigsaw",
  "biomes": "#spacefrontier:has_custom_structures",
  "step": "surface_structures",
  "spawn_overrides": {},
  "terrain_adaptation": "none",
  "start_pool": "spacefrontier:$NAME",
  "size": 1,
  "start_height": { "absolute": -$SINK },
  "project_start_to_heightmap": "WORLD_SURFACE_WG",
  "max_distance_from_center": 80,
  "use_expansion_hack": false
}
JSON

cat > "$RES/worldgen/structure_set/$NAME.json" <<JSON
{
  "structures": [
    { "structure": "spacefrontier:$NAME", "weight": 1 }
  ],
  "placement": {
    "type": "minecraft:random_spread",
    "spacing": $SPACING,
    "separation": $SEPARATION,
    "salt": $SALT
  }
}
JSON

# Постройки появляются на Луне и Марсе (у обеих планет биом minecraft:the_void)
cat > "$RES/tags/worldgen/biome/has_custom_structures.json" <<JSON
{
  "values": [ "minecraft:the_void" ]
}
JSON

echo "Готово: постройка '$NAME' добавлена. Теперь пересобери мод: ./gradlew clean build"
