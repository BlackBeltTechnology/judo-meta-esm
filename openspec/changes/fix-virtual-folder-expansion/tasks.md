# Tasks: Fix Virtual Folder Expansion

## Phase 1: Investigation & Debugging

### Task 1.1: Add Debug Logging to Adapter Factory
- [ ] Add logging to `EsmItemProviderAdapterFactory.adapt()` methods
- [ ] Log when `isFactoryForType()` is called and what it returns
- [ ] Log when adapters are created for `VirtualFolderNode`
- [ ] Rebuild and test to see if our factory is even being called

### Task 1.2: Trace Sirius Content Provider Chain
- [ ] Find Sirius's plugin.xml and identify navigator content extensions
- [ ] Identify which content provider class Sirius uses for Model Explorer
- [ ] Check if it extends `AdapterFactoryContentProvider` or uses something else
- [ ] Document the content provider hierarchy

### Task 1.3: Identify the ComposedAdapterFactory Instance
- [ ] Add breakpoint/logging in `JudoResourceAdapterSessionListener`
- [ ] Trace which `ComposedAdapterFactory` instances exist
- [ ] Determine if the factory we inject is the one Sirius uses
- [ ] Find where Sirius creates its adapter factory

### Task 1.4: Test hasChildren Call Path
- [ ] Add logging to `VirtualFolderNode.hasChildren()`
- [ ] Add logging to `ItemProvider.hasChildren()` (if possible via override)
- [ ] Verify if `hasChildren()` is ever called on virtual folders
- [ ] If not called, trace why the content provider skips it

## Phase 2: Solution Implementation (Based on Investigation)

### Task 2.1: Implement Chosen Solution
- [ ] Based on investigation, choose Solution A, B, C, or D
- [ ] Implement the minimal viable solution
- [ ] Test with TransferObjectType containing attributes
- [ ] Test with EntityType containing relations and operations

### Task 2.2: Handle Edge Cases
- [ ] Empty folders (should not appear)
- [ ] Folders with single child
- [ ] Nested expansion (folder → child → grandchild)
- [ ] Refresh after model changes

### Task 2.3: Clean Up Failed Approaches
- [ ] Remove unnecessary code from failed attempts
- [ ] Remove unused imports
- [ ] Remove debug logging (or make it configurable)
- [ ] Ensure no performance regression

## Phase 3: Validation

### Task 3.1: Manual Testing
- [ ] Virtual folders appear for TransferObjectType
- [ ] Virtual folders appear for EntityType
- [ ] Attributes folder expands to show DataMember elements
- [ ] Relations folder expands to show relation elements
- [ ] Operations folder expands to show Operation elements
- [ ] View/Form/Table remain as siblings
- [ ] Icons and labels correct for all elements

### Task 3.2: Regression Testing
- [ ] Existing Model Explorer functionality works
- [ ] Double-click opens elements in editor
- [ ] Context menus work on virtual folder children
- [ ] Selection synchronization with diagram works

## Dependencies

- Task 1.1-1.4 can run in parallel (investigation)
- Task 2.x depends on completing Phase 1
- Task 3.x depends on completing Phase 2

## Notes

### Files Modified (Current State)
- `VirtualFolderNode.java` - Now extends `ItemProvider`
- `EsmItemProviderAdapterFactory.java` - Has `VirtualFolderAdapter` inner class
- `EsmNavigatorContentProvider.java` - Implements `ITreeContentProvider`
- `EsmNavigatorLabelProvider.java` - Implements `ILabelProvider`
- `VirtualFolderAdapterFactory.java` - Eclipse Platform adapter factory
- `JudoResourceAdapterSessionListener.java` - Session injection attempt
- `plugin.xml` - Navigator content extension, adapter factory registrations

### Key Questions to Answer
1. Is `EsmItemProviderAdapterFactory.adapt()` ever called for `VirtualFolderNode`?
2. Is `VirtualFolderNode.hasChildren()` ever called?
3. What `ComposedAdapterFactory` does Sirius Model Explorer use?
4. Does Sirius have a custom content provider that bypasses standard EMF?
