# Beacon · Android home and hazard flows

**Scope:** Native Android demo, one app. **Mode:** Operate. **Audience:** Residents, farmers, outdoor workers/supervisors, and emergency operators. **Job:** See which demo hazard needs attention first, then open the relevant action plan. **Proof:** Local formula changes and explicitly simulated scenario values. **Constraints:** English, Compose/Material 3, API 35+, offline, manual region, system theme, no map, no trained neural-net weights. **Open:** Device screenshots and build verification depend on completing an Android toolchain install; no device-connected or SDK image is presumed.

## Direction contract

**THESIS:** Beacon puts the next action ahead of its numbers and refuses to merge flood and heat into one misleading scale.

**OWN-WORLD:** A warm, low-glare operating surface with Material 3 cards and standard navigation. Beacon Flood uses the concept file’s ink/river-green/amber/rust family; Beacon Heat uses dark earth/shade/sun/heat. Shared surfaces stay quiet; color labels are paired with words and icons and never stand alone.

**STORY:** A resident lands on the nearest-onset card, opens a simulated Qift flood route, and can change onset times in the simulator. If onset times tie, both hazard actions appear separately. The worker then opens Heat, changes weather inputs, and sees the published WBGT estimate recompute. The example route and weather values are Qift-only; other selected regions carry an explicit no-local-data warning.

**FIRST VIEWPORT:** Top app region and Qift selector; a visible simulation label; one large Decision Card for the nearest onset with a single primary action; below it two small Flood/Heat indicator summaries and a simulator entry. Material bottom navigation keeps Home, Flood, Heat, and Settings reachable.

**FORM:** seed:1c6b45399e9f7d3b; assigned warm consumer app surface, adapted to preserve two confirmed hazard identities and standard Android controls. Signature move: drag either onset control in Simulator; the home decision swaps to the nearer hazard, and an exact tie expands into two equal action rows.

**FINISH:** "unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance"
