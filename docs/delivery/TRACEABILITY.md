# Requirements traceability and gap closure
This table maps the whole public-safe discussion to implementation, not just the first MVP. F IDs from expanded context, J IDs from PRD, A/B/C/D/E from phase plan, Q from UI QA, N from interface quality. Every requirement has an owner and a proof; all implementation tests currently unrun.
| Requirement | Phase | Owning module | Tasks | Verification |
|---|---|---|---|---|
| F01/J01 share product link like KakaoTalk | P0 | app/import + domain | A01–A03 | Q01–Q03,N06 |
| F01/J02 paste link and unsupported fallback | P0 | import | A01–A03 | Q01,Q08,N05 |
| F01 product title/variant/price/material/size metadata | P0 fixture,P2 approved live | core:data/catalog | A03,B03 | Q02,Q20,N05,N08 |
| F01/J04 faceless dark charcoal avatar, true 3D | P0 | rendering/asset | E02,A05 | Q05,Q07,N02 |
| F01/J04 garment swap and rotate | P0 | studio/renderer | A05,A06 | Q05,Q06,N04 |
| F01/J04 persistent neutral customizable avatar | P0,P3 | domain/rig | E02,A06,C06 | Q04,Q07,N09 |
| F01 offline save and restart | P0 | Room/cache | A04,A07,A08 | Q04,N01 |
| F02/J03 digital wardrobe photo/manual, search, edit/delete | P1 | wardrobe/data | B01 | Q04,Q15,N07 |
| F02/J05 combine owned/prospective garments | P1 | domain/outfit | B02 | Q19,N01 |
| F03/J06 tomorrow outfit, occasion/weather/reminder | P1 | stylist/plan | B02,B06 | Q19,N10 |
| F03 persistent personal AI memory, explain/swap | P1 | stylist/domain | B05,B07 | Q19,Q15,N07 |
| F01 FASHN still preview, quality experiment | P2 optional | asset-worker | E01,B04 | Q07,Q21,N12 |
| F01 URL/photo → reusable 3D garment | P2 | asset-worker/garment | C03,B09,E03 | Q07,Q14,N04,N12 |
| F01 mobile live tracking | P3 | tracking/rig | C01,C06 | Q11–Q13,N09 |
| F01 mobile real-time AR, cloth/occlusion | P3 | renderer/garment | C02,C07,C08 | Q07,Q12,Q13,N02,N03 |
| F05/J09 cosmetics and color exploration | P4 | tracking/cosmetics | C05,C09 | Q13,Q15,N03,N07 |
| F04/J07 short-form product discovery | P5 | discover/content | E04,C04,C10 | Q08,Q10,Q17,Q18 |
| F04/J08 private home shopping/showroom | P5 | showroom/stylist | C04,C10,C11 | Q17,Q19,Q20 |
| F06/J10 merchant plugin/app link | P6 | sdk/commerce | D01 | Q16,Q20,N11 |
| F06/J11 inventory and aggregate demand | P6 | inventory/analytics | D02,D04,D05 | Q15,Q16,Q18,N07,N11 |
| F06 partner product digital asset data | P2/P6 | catalog/worker/sdk | B03,C03,D01 | Q21,N05,N12 |
| F07/J12 private virtual space/meeting | P7 | future meeting | D03,D06 | consent, leave/block/report, separate safety review |
| Cross-cutting rights/provenance / @shopbrynor attribution | all | asset registry/agent | E02,E01,B03,E04 | Q21,N05 |
| Cross-cutting device performance, privacy, accessibility | all | app/renderer/backend | A08,C08,D04 | N01–N12,Q09–Q18 |

## Resolved planning holes
1. Old roadmap mixed priority labels and phase numbers; canonical P0–P7 now explicit. Existing IDs retained and mapped.
2. Prior high-level graph omitted compile-time dependencies vs runtime flows, camera lifecycle, assets/jobs, ERD, merchant trust boundaries; architecture/01–05 cover them.
3. Android module layout was ambiguous; start with four Gradle modules, expand when justified.
4. FASHN/GarmentCode/Filament output types are distinct; E01 independent of E02; 2D does not produce GLB.
5. Missing long-term tasks for memory, weather, content, inventory validation and meeting safety now assigned.
6. The original goal included avatar customization and product sizing; initial neutral avatar presets and merchant-provided size metadata are supported goals, not personalized body assessment. Accurate body reconstruction/fit is unresolved R&D, not a promised gate.
7. Actual source images, approved merchant APIs, GPU/device benchmarks, app code, trained models and license audits are still open. No evidence has been invented.
