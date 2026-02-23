# ai-usage-log.md — AI Tool Usage Log

> As required by the assignment: every AI tool used, what it was used for,
> and an honest assessment of how well it worked.

---


---

## What Claude Did Well


- **Error handling** — added graceful degradation (LLM_ENABLED flag) proactively
- **Code structure** — clean separation of concerns across config/pages/utils/tests


## What Needed Human Intervention

| Issue | What I Had to Fix Manually |
|-------|---------------------------|
| `getSimpleName()` on IClass | Changed to `getRealClass().getSimpleName()` |
| `Thread.getId()` deprecated | Changed to `Thread.threadId()` |
| Resource leak on ResponseBody | Wrapped in nested try-with-resources |
| Wrong networknt version `4.31.1` | Corrected to `1.0.83` |
| Integer division in pass rate | Added `(float)` cast |
| `record` syntax error in Eclipse | Converted to regular static class |

---

## Time Saved Estimate

| Without AI | With AI |
|------------|---------|
| ~12-15 hours for full framework | ~3-4 hours including fixes |
| Manual boilerplate for every class | Generated in minutes |
| Had to research TestNG listener API | Claude knew the correct hooks |

---

## Honest Assessment

Claude was used as a **pair programmer**, not a replacement for thinking.
Every generated file was reviewed, understood, and fixed where needed.
The prompts were written with specific technical requirements — vague prompts
produced vague output (as documented in prompts.md).

The LLM integration (Task 3) was designed by Claude but the architectural
decision of WHY Option A over Option B was a genuine engineering judgement call.
