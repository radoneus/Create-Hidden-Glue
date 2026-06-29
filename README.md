# Create: Hidden Glue

Create: Hidden Glue adds two hidden glue items for Create and Create: Aeronautics/Simulated builds. The goal is to make hidden bases, large doors, and other moving contraptions possible without exposing every glued area through the normal green or yellow outlines. The internal mod ID is still `invincibleglue` to keep existing worlds, item IDs, and recipes compatible.

Create: Hidden Glue додає два приховані клеї для збірок з Create і Create: Aeronautics/Simulated. Мета мода - дозволити будувати приховані бази, великі ворота та інші рухомі конструкції без того, щоб гравець бачив усі склеєні області через стандартні зелені або жовті рамки. Внутрішній mod ID лишається `invincibleglue`, щоб не ламати існуючі світи, ID предметів і рецепти.

This mod was developed with AI assistance.

Цей мод було розроблено за допомогою AI.

## Current Version / Поточна Версія

- Mod ID: `invincibleglue`
- Version / Версія: `1.0.0`
- Minecraft: `1.21.1`
- Loader: NeoForge `21.1.228+`
- Built jar / Зібраний jar: `build/libs/create-hidden-glue-1.0.0.jar`

## Dependencies / Залежності

This mod requires Create `6.0.10+`, Create: Aeronautics bundled `1.3.0`, and Simulated `1.3.0+`. For local development, the required compile/runtime jars are expected in the project root and in `libs/`. They are intentionally ignored by git.

Мод потребує Create `6.0.10+`, Create: Aeronautics bundled `1.3.0` і Simulated `1.3.0+`. Для локальної розробки потрібні compile/runtime jar-файли мають лежати в корені проєкту та в `libs/`. Вони навмисно ігноруються git.

## Items / Предмети

### Hidden Super Glue

ID: `invincibleglue:invisible_super_glue`

Hidden Super Glue works like Create Super Glue, but the glue links it creates are marked as hidden. They are not revealed by the normal Create glue highlight, even when holding regular Super Glue. Use it the same way as regular Create Super Glue.

Прихований суперклей працює як звичайний Create Super Glue, але створені ним склейки позначаються як приховані. Вони не розкриваються стандартним підсвічуванням Create, навіть коли в руці звичайний Super Glue. Використовується так само, як звичайний Create Super Glue.

Recipe / Рецепт:

- `create:super_glue`
- `minecraft:phantom_membrane`

### Hidden Honey Glue

ID: `invincibleglue:invisible_honey_glue`

Hidden Honey Glue creates real Simulated/Aeronautics `HoneyGlueEntity` areas, so Aeronautics physics still works normally. The created honey glue areas are marked as hidden and are not revealed by the normal Honey Glue highlight. Right-click one block to set the first point, then right-click a second block to create the hidden honey glue area between those points.

Прихований медовий клей створює справжні `HoneyGlueEntity` області з Simulated/Aeronautics, тому фізика Aeronautics працює як звичайно. Створені honey glue області позначаються як приховані й не розкриваються стандартним підсвічуванням Honey Glue. Натисни ПКМ по першому блоку, потім ПКМ по другому блоку, щоб створити приховану honey glue область між цими точками.

Recipe / Рецепт:

- `simulated:honey_glue`
- `minecraft:phantom_membrane`

## Creative Tab / Творча Вкладка

Both items are available in a dedicated creative inventory tab named `Create: Hidden`. They are not added to the default tools tab.

Обидва предмети знаходяться в окремій вкладці творчого інвентаря з назвою `Create: Hidden`. Вони не додаються у стандартну вкладку інструментів.

## Visibility Behavior / Поведінка Видимості

Hidden Super Glue hides its glue entities from the standard Create highlight. Hidden Honey Glue marks its `HoneyGlueEntity` instances as hidden and filters them in the Simulated client handler. A short placement outline may appear as action feedback, but placed hidden glue should not have persistent reveal outlines.

Hidden Super Glue приховує свої glue entity від стандартного підсвічування Create. Hidden Honey Glue позначає свої `HoneyGlueEntity` як приховані та фільтрує їх у клієнтському handler Simulated. Коротка рамка під час самої постановки може з'являтися як feedback дії, але після встановлення прихований клей не повинен мати постійного підсвічування.

Hidden glue placed by older development builds may not have the hidden marker. Remove and place those areas again with the current version.

Приховані склейки, поставлені старішими dev-версіями, можуть не мати hidden-маркера. Їх краще прибрати й поставити заново актуальною версією.

## Build / Збірка

Run the Gradle build with Java 21:

Запусти Gradle-збірку з Java 21:

```bash
env GRADLE_USER_HOME=/tmp/gradle-home JAVA_HOME=/usr/lib/jvm/java-21-openjdk gradle build
```

After a successful build, the jar is created here:

Після успішної збірки jar буде створено тут:

```text
build/libs/create-hidden-glue-1.0.0.jar
```

## Technical Notes / Технічні Нотатки

`HiddenGlueItem` extends Create `SuperGlueItem`. `HiddenHoneyGlueItem` extends Simulated `HoneyGlueItem`, but uses its own `useOn` workflow for stable hidden honey glue placement.

`HiddenGlueItem` наслідує Create `SuperGlueItem`. `HiddenHoneyGlueItem` наслідує Simulated `HoneyGlueItem`, але має власний `useOn` workflow для стабільного встановлення hidden honey glue областей.

`SuperGlueEntityMixin` and `HoneyGlueEntityMixin` add hidden markers to glue entities. `SuperGlueSelectionHandlerMixin` and `HoneyGlueClientHandlerMixin` remove hidden entities from the normal highlight/render selection flow.

`SuperGlueEntityMixin` і `HoneyGlueEntityMixin` додають hidden-маркери до glue entity. `SuperGlueSelectionHandlerMixin` і `HoneyGlueClientHandlerMixin` прибирають hidden entity зі стандартного highlight/render selection flow.
