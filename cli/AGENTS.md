# Judo ESM-CLI Usage Guide

This guide provides a comprehensive overview of the Judo ESM Command-Line Interface (CLI), a powerful tool for interacting with ESM models.

> **⚠️ Important:** Always use `mvn` instead of `mvnd` for building. Using `mvnd` can cause compatibility issues with Eclipse Tycho plugins.

## 1. Running the CLI

The CLI is a runnable JAR file. You can execute it using `java -jar`.

**Jar Location:** `judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar`

> **Note:** The version number in the JAR filename depends on the current build version. Check the `target` directory for the actual filename.

### 1.1. Server Lifecycle

The CLI operates in a client-server mode where a background server holds the model in memory.

#### Start Server

Start the CLI server as a background process:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar start
```

#### Check Server Status

Verify the server is running:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar status
```

#### Stop Server

Stop the server gracefully:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar stop
```

To force stop without saving:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar stop --force
```

## 2. Working with Models

### 2.1. Loading a Model

Load an existing model into memory:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar model --load <path/to/model.model>
```

### 2.2. Creating a New Model

Create a new, empty model file:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar model <path/to/new/model.model> --create
```

### 2.3. Saving Changes

Save all modifications to the currently loaded model:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar model --save
```

## 3. Querying the Model (GraphQL)

The CLI uses GraphQL to query the model. Use the `query` command.

**Syntax:**
```bash
java -jar ... query <type> <graphql-query>
```

### 3.1. Listing Elements

List all elements of a specific type (e.g., `package`, `entitytype`):

```bash
# List all packages
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar query package "{ items { fqn name } }"

# List all entity types
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar query entitytype "{ items { fqn name } }"
```

### 3.2. Filtering

You can filter items in the GraphQL query (if supported by the schema, check introspection).

### 3.3. Introspection

You can use standard GraphQL introspection to discover the schema.

```bash
# Introspect types
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar query entitytype "{ __schema { types { name } } }"
```

## 4. Modifying the Model

### 4.1. Creating Elements

Create new model elements with the `create` command:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar create <type> --attr <attribute>=<value> [--attr ...]
```

*Example:*
```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar create package --attr name=test_package --attr container=rackinspect
```

### 4.2. Updating Elements

Modify existing elements with the `update` command:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar update <type> <fqn> --attr <attribute>=<newValue>
```

*Example:*
```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar update package rackinspect::test_package --attr name=renamed_package
```

### 4.3. Deleting Elements

Remove elements from the model:

```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar delete <type> <fqn> --yes
```

*Example:*
```bash
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar delete entitytype rackinspect::test_package::TestEntity --yes
```

## 5. Example Workflow

```bash
# 1. Start the server
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar start

# 2. Load the model
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar model --load ~/rackinspect/model/rackinspect.model

# 3. List packages
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar query package "{ items { fqn name } }"

# 4. Create a new package
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar create package --attr name=test_pkg --attr container=rackinspect

# 5. Save changes
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar model --save

# 6. Stop server
java -jar judo-ng/models/judo-meta-esm/cli/target/hu.blackbelt.judo.meta.esm.model.cli-<version>.jar stop
```



