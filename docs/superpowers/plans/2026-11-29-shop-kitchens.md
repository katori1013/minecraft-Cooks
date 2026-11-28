# 店ごとのキッチン Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** キッチンに店と番号を持たせ、ラウンドの店 × チームの番号でキッチンを決める。スポーンをワンドで登録できるようにする。

**Architecture:** 判定と割り当ては Bukkit に依らない `core.kitchen.KitchenSlots` と `core.kitchen.SpawnPoint` に置いて単体テストする。paper 側(Kitchen、KitchenRegistry、MatchManager、CgCommand、WandListener)はそれを呼ぶだけにする。

**Tech Stack:** Java 21、Paper API 1.21.11、JUnit 5.11

**Spec:** `docs/superpowers/specs/2026-11-29-shop-kitchens-design.md`

## Global Constraints

- コミットは依頼者の同意があるときだけ(CLAUDE.md)。各タスクの終わりはコミットではなく、テストが通ることを確かめる
- テストはこの環境では Gradle が動かないため、`scratchpad/runtests.sh`(javac + JUnit Launcher)で回す。全件が通ること
- 文面は日本語、`messages.yml` に置く

## Review Focus

- ノーマルマッチの休憩中に、次のラウンドのキッチンで練習を始められないこと(`isBusy` が試合で使う全キッチンを見る)
- 番号を指定したチームと、指定のないチームが混ざったとき、同じ番号が2チームに割り当てられないこと
- 店か番号のない古いキッチンが `kitchens.yml` にあっても、読み込みで落ちないこと
- `recipes.yml` を変えて店が消えたあとでも、`/cg kitchen list` と試合の開始チェックが落ちないこと
- 試合中に抜けて戻った人が、いまのラウンドのキッチンに戻ること

---

### Task 1: KitchenSlots(core)

**Files:**
- Create: `src/main/java/jp/minecraftcooks/core/kitchen/KitchenSlots.java`
- Test: `src/test/java/jp/minecraftcooks/core/kitchen/KitchenSlotsTest.java`

**Interfaces:**
- Produces:
  - `record Slot(String kitchenId, String shop, int number, boolean ready)`
  - `KitchenSlots(Collection<Slot>)`
  - `Optional<Slot> find(String shop, int number)`
  - `SortedSet<Integer> usableNumbers(List<String> shops)`: 全店に ready なキッチンがある番号
  - `List<String> missing(int number, List<String> shops)`: その番号で足りない店(ないか ready でない)
  - `Assignment assign(List<String> teams, Map<String,Integer> fixed, List<String> shops, Random rnd)` → `record Assignment(Map<String,Integer> numbers, Optional<Problem> problem)`。`Problem` は `record Problem(String kind, String team, int number, List<String> shops)`。kind: `"missing"`(指定番号が使えない)、`"not-enough"`(空き番号が足りない)

- [ ] テスト: `findByShopAndNumber`、`usableNeedsEveryShopReady`、`fixedNumberKept`、`fixedNumberMissingReportsShops`、`freeTeamsGetDistinctUnusedNumbers`、`notEnoughNumbers`、`quickNeedsOnlyOneShop`
- [ ] 失敗を確かめる → 実装 → 全件通す

### Task 2: SpawnPoint(core)

**Files:**
- Create: `src/main/java/jp/minecraftcooks/core/kitchen/SpawnPoint.java`
- Test: `src/test/java/jp/minecraftcooks/core/kitchen/SpawnPointTest.java`

**Interfaces:**
- Produces: `record SpawnPoint(double x, double y, double z, float yaw)`、`static SpawnPoint onTopOf(BlockPos block, float playerYaw)`(yaw は 0/90/180/-90 に丸める)、`static BlockPos blockUnder(double x, double y, double z)`

- [ ] テスト: `centersOnTopOfBlock`、`snapsYawToNearestCardinal`(10→0、80→90、-170→180、-100→-90、350→0)、`blockUnderInvertsOnTopOf`
- [ ] 失敗を確かめる → 実装 → 通す

### Task 3: チームの番号(TeamRoster)

**Files:**
- Modify: `src/main/java/jp/minecraftcooks/core/team/TeamRoster.java`
- Test: `src/test/java/jp/minecraftcooks/core/team/TeamRosterTest.java`

**Interfaces:**
- Produces: `assignNumber(String teamId, Integer number)`(null で外す。同じ番号の別チームからは外す)、`Optional<Integer> numberOf(String teamId)`。`assignKitchen`/`kitchenOf`/`teamOfKitchen` は消す

- [ ] `rejoinKeepsTeam` を番号に書き換え、`assignNumberMovesFromOtherTeam` を足す → 失敗 → 実装 → 通す

### Task 4: キッチンの店と番号(paper)

**Files:**
- Modify: `paper/kitchen/Kitchen.java`(`shop`、`number` と getter/setter、`isReady()`)、`paper/kitchen/KitchenRegistry.java`(読み書き、`slots()`、`findSlot(shop, number)`、`ownerOf(shop, number)`)、`paper/command/CgCommand.java`(create、setshop、list、practice、team kitchen、タブ補完)、`src/main/resources/messages.yml`

- [ ] コンパイルと全テストが通る

### Task 5: 試合(MatchManager)

**Files:**
- Modify: `paper/match/MatchManager.java`、`messages.yml`

- 開始時に `KitchenSlots.assign` を使い、結果を `roster.assignNumber` に入れる。`Problem` をメッセージにする
- `reserved`(試合で使うキッチンIDの集合)を持ち、`isBusy` はそれを見る。`cleanup` で空にする
- `beginRound` は `registry.findSlot(shop, number)` のキッチンを使う

- [ ] コンパイルと全テストが通る

### Task 6: スポーンのワンド

**Files:**
- Modify: `paper/kitchen/WandListener.java`(mode `spawn`)、`paper/item/CustomItems.java`(表示名)、`paper/command/CgCommand.java`(wand の `spawn`、補完)、`messages.yml`

- [ ] コンパイルと全テストが通る

### Task 7: ドキュメント

**Files:**
- Modify: `docs/運営ガイド.md`、`docs/運営仕様書.md`、`docs/design.md`

- [ ] 新しいコマンドと流れに合わせる
