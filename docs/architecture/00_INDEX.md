# Architecture baseline v0.2
This directory is the canonical graphical architecture specification. All Mermaid blocks are editable source rendered by GitHub; no proprietary diagram editor is required. These are target designs, not evidence of implemented software.
| Diagram | Scope |
|---|---|
| [01 System context and deployment](01_SYSTEM.md) | C4 context, containers, trust boundaries, offline/online deployment |
| [02 Android software design](02_ANDROID.md) | layers, compile-time dependencies, runtime sequence, lifecycle, navigation |
| [03 Graphics and AI pipelines](03_RENDER_AI.md) | asset acquisition, model choice, rig, tracking, frame timing, fallback |
| [04 Backend and data](04_BACKEND_DATA.md) | jobs, ERD, sync, agent, commerce, inventory, deployment |
| [05 Interfaces and quality](05_INTERFACES.md) | interface ownership, data contracts, error/state/quality budgets |
| [Phase plan](../delivery/PHASE_PLAN.md) | canonical phases, gates, work breakdown, dependencies |
| [Traceability](../delivery/TRACEABILITY.md) | product feature → modules → tasks → tests |
Read this directory with the existing implementation playbook. In conflicts, the phase IDs and dependency rules in PHASE_PLAN.md take precedence over shorthand P0/P1/P2/P3 and earlier informal Phase 1–8 descriptions. Existing A/B/C/D task IDs are retained; additional tasks have explicit IDs. This does not replace product or safety requirements.
