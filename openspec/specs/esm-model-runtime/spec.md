# esm-model-runtime Specification

## Purpose
Documents the ESM model loading, resource management, caching, and validation orchestration infrastructure — the runtime support layer between the raw EMF model and higher-level consumers (designer, generator, OSGi).

## Architecture

```
┌────────────────────────────────────────────────────────────┐
│                    Consumer Code                            │
│  (Designer, Generator, OSGi Bundle Tracker, Tests)         │
└──────────────────────┬─────────────────────────────────────┘
                       │
┌──────────────────────▼─────────────────────────────────────┐
│  EsmModel (facade)                                          │
│  ├── load / save / validate                                 │
│  ├── toDictionary() for OSGi service properties             │
│  └── Builder pattern for configuration                      │
└──────────────────────┬─────────────────────────────────────┘
                       │
┌──────────────────────▼─────────────────────────────────────┐
│  EsmModelResourceSupport (stream API)                       │
│  ├── getStreamOf(Class) → type-safe traversal               │
│  ├── getStreamOfEsm*() → generated accessors per type       │
│  └── Wraps EMF ResourceSet                                  │
└──────────────────────┬─────────────────────────────────────┘
                       │
┌──────────────────────▼─────────────────────────────────────┐
│  EMF ResourceSet                                            │
│  ├── EsmResourceFactoryImpl → EsmResourceImpl               │
│  │   └── XMI serialization with UUIDs, UTF-8                │
│  └── Standard EMF infrastructure                            │
└────────────────────────────────────────────────────────────┘

Side components:
┌────────────────────┐    ┌──────────────────────┐
│  EsmModelCache     │    │  EsmEpsilonValidator  │
│  Guava LoadingCache│    │  EVL script execution │
│  Per-ResourceSet   │    │  Injects esmUtils     │
│  Auto-invalidation │    │  Parallel validation  │
└────────────────────┘    └──────────────────────┘
```

## Requirements

### Requirement: EsmModel Facade
The `EsmModel` class (generated) SHALL provide the primary entry point for loading, saving, and querying ESM models.

#### Construction
Built via `EsmModelBuilder` with:
| Parameter | Type | Required | Description |
|-----------|------|----------|-------------|
| `name` | String | yes | Model name |
| `version` | String | no | Model version |
| `uri` | URI | no | Model URI |
| `resourceSet` | ResourceSet | no | Custom ResourceSet |
| `uriHandler` | URIHandler | no | Custom URI resolution |

#### Loading
| Method | Description |
|--------|-------------|
| `loadEsmModel(LoadArguments)` | Load from file, stream, or URI |
| `loadEsmModel(URI)` | Load from URI shorthand |
| `loadEsmModel(InputStream, URI)` | Load from stream |

#### Saving
| Method | Description |
|--------|-------------|
| `saveEsmModel(SaveArguments)` | Save with configuration |

#### Service Integration
| Method | Description |
|--------|-------------|
| `toDictionary()` | Convert to `Dictionary<String, Object>` for OSGi service properties |

### Requirement: EsmModelResourceSupport
The `EsmModelResourceSupport` class (generated) SHALL wrap an EMF ResourceSet with Java 8 Stream-based model traversal.

#### Type-Safe Stream Accessors
For every EClass in the ESM metamodel, a `getStreamOfEsm<Package><ClassName>()` method SHALL be generated, returning `Stream<ClassName>`.

Examples:
- `getStreamOfEsmStructureEntityType()` → `Stream<EntityType>`
- `getStreamOfEsmUiTransferObjectView()` → `Stream<TransferObjectView>`
- `getStreamOfEsmAccesspointActorType()` → `Stream<ActorType>`

#### Generic Stream Access
| Method | Description |
|--------|-------------|
| `all()` | Stream of all EObjects in all resources |
| `getStreamOf(Class<T>)` | Stream of all instances of a specific Java type |

### Requirement: EsmResourceImpl (Custom XMI Resource)
The `EsmResourceImpl` class SHALL extend XMIResourceImpl with ESM-specific serialization.

#### Configuration
| Setting | Value | Purpose |
|---------|-------|---------|
| `useUUIDs()` | `true` | Stable cross-references across save/load cycles |
| `OPTION_ENCODING` | `"UTF-8"` | Unicode text encoding |
| `OPTION_DECLARE_XML` | `true` | XML declaration in output |
| `OPTION_KEEP_DEFAULT_CONTENT` | `true` | Preserve default values in serialization |

### Requirement: EsmModelCache
The `EsmModelCache` class SHALL provide performance-optimized model queries via Guava LoadingCache.

#### Cache Architecture
- **Scope**: One cache instance per ResourceSet
- **Invalidation**: `EContentAdapter` detects model changes and evicts cache
- **Expiry**: Configurable via `EsmModelCacheExpiration` system property (default: 5 seconds)
- **Thread Safety**: Guava LoadingCache provides concurrent access

#### Cached Queries
| Query | Return Type | Description |
|-------|-------------|-------------|
| `getAllContentsForType(Class<T>)` | `EList<T>` | All instances of a type in the model |

#### Reverse Indexes
| Index | Key | Value | Description |
|-------|-----|-------|-------------|
| Actor → Types | ActorType | Set&lt;TransferObjectType&gt; | All TOs exposed by an actor |
| Type → Actors | TransferObjectType | Set&lt;ActorType&gt; | All actors that expose a TO |
| AccessPoint → Types | TransferObjectType | Set&lt;TransferObjectType&gt; | Transitive closure of exposed TOs |
| AccessPoint → Relations | TransferObjectType | Set&lt;RelationFeature&gt; | All exposed relations |
| AccessPoint → Operations | TransferObjectType | Set&lt;Operation&gt; | All exposed operations |

#### Scenario: Cache invalidation on model change
- **GIVEN** a cached EsmModelCache for a ResourceSet
- **WHEN** any model element is added, removed, or modified
- **THEN** the cache SHALL be invalidated automatically via the EContentAdapter

### Requirement: EsmEpsilonValidator
The `EsmEpsilonValidator` class SHALL orchestrate EVL validation of ESM models.

#### Validation Flow
1. Resolve EVL script URI (`esm.evl` master file that imports all validation files)
2. Create Epsilon EVL execution context
3. Inject `esmUtils` as a context variable (EsmUtils instance for validation helper methods)
4. Execute validation with `parallel(true)` for performance
5. Return validation results as list of errors/warnings

#### Script Resolution
| Environment | URI Resolution |
|-------------|---------------|
| Filesystem | Direct file path to `validations/` directory |
| JAR | `jar:` URI pointing to EVL files inside JAR |
| OSGi bundle | Bundle entry resolution |

#### Key Methods
| Method | Description |
|--------|-------------|
| `validateEsm(Logger, EsmModel, URI)` | Validate model, throws EsmValidationException on failure |
| `calculateEsmValidationScriptURI()` | Resolve the EVL script location |

### Requirement: EsmResourceFactoryImpl
The `EsmResourceFactoryImpl` class SHALL register as an EMF ResourceFactory, creating `EsmResourceImpl` instances for ESM model URIs.

#### Scenario: Resource creation
- **WHEN** EMF ResourceSet encounters an ESM model URI
- **THEN** `EsmResourceFactoryImpl.createResource(URI)` SHALL return a new `EsmResourceImpl`
