# Change: Add Real-World Scale Model Performance Test

## Why

The existing performance test (`EsmValidationPerformanceTest`) uses a synthetically generated model with 150 entities. While useful for controlled benchmarking, it doesn't represent real-world model complexity. This change adds performance testing using a generated model with production-scale characteristics to:

1. Validate that EVL and Zeta produce equivalent results on complex models
2. Measure performance on realistic model complexity
3. Provide confidence that validation parity holds for production use cases

## What Changes

- Add new test class `EsmRealWorldValidationTest` that generates a production-scale model
- Generate model with characteristics similar to production models (based on rackinspect metrics)
- Extract and log model characteristics (entity count, attributes, relations, UI elements)
- Run both EVL and Zeta validation and compare results
- Measure and report performance metrics for both validators

### Generated Model Characteristics (production-scale)

| Metric | Target Count |
|--------|-------------|
| Entity types | 71 |
| Transfer object types | ~142 |
| Data members | ~1,000 |
| Relations | ~355 |
| Operations | ~95 |
| UI elements | ~3,000+ |
| Actor types | 1 |
| Total elements | ~9,000 |

This model is significantly more complex than the synthetic test (150 entities, ~5,000 elements).

## Impact

- Affected modules: `model-test/`
- New test file: `EsmRealWorldValidationTest.java`
- No external model files required (self-contained test)
- No changes to production code
- No breaking changes

## Out of Scope

- Changes to the validation framework itself
- Fixing any validation discrepancies found (separate issue)
