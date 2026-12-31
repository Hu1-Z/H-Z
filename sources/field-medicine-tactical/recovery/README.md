# Recovery of HZSurvival 2.1.3-ruslan.5

Recovered baseline and Alpha 4.3 integration. The collaborator-provided baseline SHA-256 is
`963cfc118916f9a77bd3dba7b0eb4f883bcfe8a9135bc92859067e10daa60921`.

The original complete 117-file recovered Java source tree is checked in under
`recovered/src/main/java`. 51 existing 2.1.2 source files were preserved
from Git where the entire corresponding class family is byte-identical
in the two released JARs; the other 66 source roots were recovered from
2.1.3-ruslan.5 using Vineflower 1.10.1. See `source-provenance.json` and
`binary-delta.json`. This is reconstructed source, not a claim that the
collaborator's original comments and local variable names have been recovered.

## Build
Use Java 21, Gradle 8.12 and the pinned modpack's direct dependencies.
From this directory:
1. `python3 prepare_resources.py ../prebuilt/hzsurvival-2.1.3-ruslan.5.jar recovered`
2. `python3 select_dependencies.py`
3. `gradle --no-daemon clean build`
4. `python3 compare.py ../prebuilt/hzsurvival-2.1.3-ruslan.5.jar build/libs/hzsurvival-2.1.3-ruslan.5-recovered.jar`

Original assets and metadata are copied from the pinned JAR (resources only,
no .class files); only the explicitly allowlisted two new mixin entries differ. The baseline JAR is not on the recovery
module's compile classpath. The historical 2.1.2 overlay remains untouched.
No candidate should be substituted into the modpack before compiler,
ABI and gameplay validation.

## HZUndead Alpha 4.3 candidate
The recovery source now contains vertical back rifles, FracturePoint helmet
protection for TACZ head impacts (30/50/70% reduction), CAR first aid kit
three-use durability, Amoxicillin 1200-tick pain/concussion relief (including
Explosion Overhaul), and a creative-only server-validated full-health reset.
The artifact is named `hzsurvival-2.1.3-ruslan.5-recovered.jar`; its internal
mod version is deliberately retained for other installed consumers that pin
`2.1.3-ruslan.5`. Install this candidate instead of, never alongside, the
original JAR. The original binary remains unchanged. Runtime Mixin and visual
checks still require an actual Minecraft client/server playtest.
