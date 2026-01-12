# AQL Expression Categories

## 1. Simple Variable References (Keep as-is)
Expressions that are just variable references with no logic.

  92 aql:newValue
  59 aql:self
  13 aql:element
   8 aql:copiedElement
   7 aql:selectedOperations
   7 aql:selectedAttributes
   7 aql:candidate
   3 aql:target
   1 aql:views
   1 aql:selectedRelations
   1 aql:selectedEntities

## 2. Constants/Literals (Keep as-is)
Boolean values, sequences, and simple constants.

  61 aql:Sequence{true, false}
  45 aql:false
  33 aql:true
   4 aql:Sequence{ui::DialogSize::UNDEFINED, ui::DialogSize::XS, ui::DialogSize::SM, ui::DialogSize::MD, ui::DialogSize::LG, ui::DialogSize::XL}
   3 aql:Sequence{ui::ConfirmationType::NONE, ui::ConfirmationType::CONDITIONAL, ui::ConfirmationType::MANDATORY}
   3 aql:Sequence{structure::RangeType::ANY, structure::RangeType::DERIVED}
   3 aql:Sequence{1}
   3 aql:Sequence{'0..1', '1..1'}
   2 aql:Sequence{viewpoint::FontFormat::italic, viewpoint::FontFormat::bold}
   2 aql:Sequence{ui::Stretch::NONE,ui::Stretch::HORIZONTAL, ui::Stretch::VERTICAL, ui::Stretch::BOTH}
   2 aql:Sequence{ui::Fit::LOOSE, ui::Fit::TIGHT}
   2 aql:Sequence{ui::CheckboxSelection::ENABLED, ui::CheckboxSelection::DISABLED, ui::CheckboxSelection::AUTO}
   2 aql:Sequence{structure::MemberType::STORED, structure::MemberType::DERIVED}
   1 aql:Sequence{}
   1 aql:Sequence{viewpoint::FontFormat::underline, viewpoint::FontFormat::bold}
   1 aql:Sequence{ui::Vertical::TOP, ui::Vertical::BOTTOM, ui::Vertical::CENTER, ui::Vertical::SPACE_BETWEEN, ui::Vertical::SPACE_AROUND}
   1 aql:Sequence{ui::TitleFrom::LABEL, ui::TitleFrom::ATTRIBUTE}
   1 aql:Sequence{ui::TextWidget::TEXT, ui::TextWidget::INPUT}
   1 aql:Sequence{ui::TabOrientation::HORIZONTAL,ui::TabOrientation::VERTICAL}
   1 aql:Sequence{ui::Placement::DEFAULT, ui::Placement::START, ui::Placement::END,ui::Placement::TOP, ui::Placement::BOTTOM}
   1 aql:Sequence{ui::MenuOrientation::VERTICAL, ui::MenuOrientation::HORIZONTAL}
   1 aql:Sequence{ui::Layout::HORIZONTAL, ui::Layout::VERTICAL}
   1 aql:Sequence{ui::Horizontal::LEFT, ui::Horizontal::RIGHT, ui::Horizontal::CENTER, ui::Horizontal::SPACE_BETWEEN, ui::Horizontal::SPACE_AROUND}
   1 aql:Sequence{ui::EnumWidget::RADIO, ui::EnumWidget::COMBO, ui::EnumWidget::TOGGLE_BUTTONBAR}
   1 aql:Sequence{ui::ColumnSort::NONE, ui::ColumnSort::ASC, ui::ColumnSort::DESC}
   1 aql:Sequence{ui::BooleanWidget::CHECKBOX, ui::BooleanWidget::COMBO}
   1 aql:Sequence{ui::Action::SUBMIT, ui::Action::CANCEL}
   1 aql:Sequence{accesspoint::ActorKind::HUMAN, accesspoint::ActorKind::SYSTEM}
   1 aql:Sequence{accesspoint::AccessType::ALL, accesspoint::AccessType::DERIVED}
   1 aql:Sequence{'0..1', '0..*'}

## 3. Conditionals (Migrate to services)
If-then-else expressions.

  56 aql:if candidate then 'Yes' else 'No' endif 
  21 aql:if candidate <> null then candidate.name else '' endif
   5 aql:if candidate.oclIsKindOf(structure::RelationFeature) then candidate.oclAsType(structure::RelationFeature).getSimpleDisplayLabel() else '' endif
   5 aql:if candidate then 'Yes' else 'No' endif
   4 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).minValueBy else null endif
   4 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).maxValueBy else null endif
   4 aql:if candidate.oclIsKindOf(structure::DataMember) then candidate.getDisplayLabel() else '' endif
   3 aql:if self.oclAsType(structure::RelationFeatureReference).isEnabled() then self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::TwoWayRelationMember).partner else self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::TwoWayRelationMember).partner.inherited endif
   3 aql:if (self.confirmationType <> ui::ConfirmationType::NONE) then self.confirmationMessage else '' endif
   2 aql:if view <> null and view.eContainer() <> null and view.eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.name else self.name endif
   2 aql:if self.upper <> 1 then '0..*' else if self.lower == 0 then '0..1' else '1..1' endif endif
   2 aql:if self.oclIsKindOf(ui::TabularReferenceField) then self.oclAsType(ui::TabularReferenceField).getVisibleColumns() else null endif
   2 aql:if self.oclIsKindOf(namespace::Namespace) then self.oclAsType(namespace::Namespace).elements else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(structure::TransferObjectType) then Sequence{self.oclAsType(structure::TransferObjectType).view, self.oclAsType(structure::TransferObjectType).form} else null endif endif endif
   2 aql:if self.getMember().upper <> 1 then '0..*' else if self.getMember().lower == 0 then '0..1' else '1..1' endif endif
   2 aql:if self.getMember().rangeType == structure::RangeType::DERIVED then self.getMember().rangeExpression else '' endif
   2 aql:if self.getMember().memberType == structure::MemberType::DERIVED then Sequence{'0..1', '0..*'} else Sequence{'0..1', '1..1', '0..*'} endif
   1 aql:if view <> null and view.eContainer() <> null and view.eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.getDisplayLabel() else self.getDisplayLabel() endif
   1 aql:if view <> null and view.eContainer() <> null and view.eContainer().eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.getDisplayLabel() else self.getDisplayLabel() endif
   1 aql:if value.attribute <> null then value.attribute.getFQName() else '' endif + if value.claimType <> null then ' : ' + value.claimType else '' endif
   1 aql:if self.principal <> null then self.principal.getFQName() else '' endif
   1 aql:if self.oclIsTypeOf(accesspoint::ActorType) then self.menuItems->select(m | m.menuGroup == null) else self.menuItems endif
   1 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).requiredBy else null endif
   1 aql:if self.oclIsKindOf(ui::TabularReferenceField) then self.oclAsType(ui::TabularReferenceField).getVisibleFilters() else null endif
   1 aql:if self.oclIsKindOf(ui::Component) then self.oclAsType(ui::Component).hiddenBy else if self.oclIsKindOf(ui::MenuItem) then self.oclAsType(ui::MenuItem).hiddenBy else null endif endif
   1 aql:if self.oclIsKindOf(ui::Component) then self.oclAsType(ui::Component).enabledBy else if self.oclIsKindOf(ui::MenuItem) then self.oclAsType(ui::MenuItem).enabledBy else null endif endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.target.getFQName() else '' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.getUpperLabel() else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.getLowerLabel() else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.updateable else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.deleteable else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.createable else 'N/A' endif
   1 aql:if self.oclIsKindOf(namespace::Namespace) then self.oclAsType(namespace::Namespace).elements else null endif
   1 aql:if self.getModel().advanced then Sequence{operation::OperationType::INSTANCE, operation::OperationType::ABSTRACT, operation::OperationType::STATIC, operation::OperationType::INITIALIZER} else Sequence{operation::OperationType::INSTANCE, operation::OperationType::STATIC, operation::OperationType::INITIALIZER} endif
   1 aql:if self.getMember().reverseCascadeDelete then '(cascade)' else null endif
   1 aql:if self.getMember().output.upper <> 1 then '0..*' else if self.getMember().output.lower == 0 then '0..1' else '1..1' endif endif
   1 aql:if self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) then self.getMember().oclAsType(structure::TwoWayRelationMember).partner.getLineDisplayLabel() else null endif
   1 aql:if self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) then Sequence{self, self.getMember().oclAsType(structure::TwoWayRelationMember).partner} else self endif
   1 aql:if self.getMember().input.upper <> 1 then '0..*' else if self.getMember().input.lower == 0 then '0..1' else '1..1' endif endif
   1 aql:if self.getMember().input.rangeType == structure::RangeType::DERIVED then self.getMember().input.rangeExpression else '' endif
   1 aql:if self.getMember().initializer then operation::OperationType::INITIALIZER else self.getMember().operationType endif
   1 aql:if self.getMember().eContainer().mapping.target.oclAsType(structure::EntityType).getOperationReferenceByName(candidate) <> null then self.getMember().eContainer().mapping.target.oclAsType(structure::EntityType).getOperationReferenceByName(candidate).getMember().getDisplayLabel() else candidate endif
   1 aql:if self.getMember().eContainer().isMapped() then if self.getModel().advanced then Sequence{structure::MemberType::MAPPED, structure::MemberType::DERIVED, structure::MemberType::TRANSIENT} else Sequence{structure::MemberType::MAPPED} endif else if self.getModel().advanced then Sequence{structure::MemberType::TRANSIENT, structure::MemberType::DERIVED} else Sequence{structure::MemberType::TRANSIENT} endif endif
   1 aql:if self.getMember().eContainer().isMapped() then Sequence{operation::OperationType::INSTANCE, operation::OperationType::MAPPED, operation::OperationType::STATIC, operation::OperationType::INITIALIZER} else Sequence{operation::OperationType::STATIC, operation::OperationType::INITIALIZER} endif
   1 aql:if not self.textMultiLine and self.textWidget == ui::TextWidget::INPUT then self.textMask else '' endif
   1 aql:if not self.eContainer().isMapped() then Sequence{structure::MemberType::DERIVED, structure::MemberType::TRANSIENT} else Sequence{structure::MemberType::MAPPED, structure::MemberType::DERIVED, structure::MemberType::TRANSIENT} endif
   1 aql:if lineSemantic.oclIsTypeOf(measure::DurationUnit) then lineSemantic.unitType else '' endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else null endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(ui::SwitchView) then self.oclAsType(ui::SwitchView).tabs else null endif endif endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(ui::SwitchView) then self.oclAsType(ui::SwitchView).tabs else if self.oclIsKindOf(ui::ActionGroup) then self.oclAsType(ui::ActionGroup).actions else null endif endif endif endif
   1 aql:if candidate.oclIsKindOf(accesspoint::Access) then candidate.oclAsType(accesspoint::Access).getDisplayLabel() else '' endif

## 4. Type Operations (Migrate typed wrappers)
oclAsType, oclIsKindOf, oclIsTypeOf expressions.

  29 aql:self.oclAsType(ui::VisualElement).getDisplayLabel()
  24 aql:self.oclAsType(structure::DataFeatureReference).getMember()
  20 aql:self.oclAsType(structure::RelationFeatureReference).getMember()
  17 aql:self.oclAsType(ui::OperationForm)
  16 aql:self.oclIsKindOf(ui::Container)
  12 aql:self.oclAsType(ui::TabularReferenceField)
  11 aql:self.oclIsKindOf(ui::Tabular)
  11 aql:self.oclAsType(accesspoint::ActorType)
  10 aql:self.oclAsType(ui::TransferObjectView)
  10 aql:self.oclAsType(ui::TransferObjectTable)
  10 aql:self.eContainer().oclIsTypeOf(structure::TransferObjectType)
   9 aql:self.oclIsKindOf(ui::Widget) and not self.eContainer().oclIsTypeOf(ui::TableOperation)
   9 aql:self.oclAsType(ui::Container)
   9 aql:self.oclAsType(ui::Column).getDisplayLabel()
   9 aql:self.oclAsType(operation::OperationReference).getMember()
   8 aql:self.oclAsType(namespace::Namespace).elements
   8 aql:self.oclAsType(accesspoint::Access)
   7 aql:self.oclIsTypeOf(structure::TransferObjectType)
   7 aql:self.eContainer().oclIsTypeOf(structure::EntityType)
   7 aql:newContainer.oclIsKindOf(ui::Tabular)
   7 aql:newContainer.oclAsType(ui::Tabular)
   6 aql:views->size() == 1 and self.oclIsTypeOf(structure::TransferObjectType) and self.isMapped()
   6 aql:self.oclAsType(ui::MenuItem)
   6 aql:self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::OneWayRelationMember)
   6 aql:self.oclAsType(structure::DataFeatureReference).getMember().getDescription()
   5 aql:self.oclIsTypeOf(structure::EntityType)
   5 aql:self.oclAsType(structure::DataMember).dataType <> null
   5 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableRelations()->select(e | e.oclAsType(structure::RelationFeature).lower == self.getMember().lower and e.oclAsType(structure::RelationFeature).upper == self.getMember().upper and e.oclAsType(structure::RelationFeature).target == self.getMember().target.oclAsType(structure::TransferObjectType).mapping.target)->sortedBy(e | e.name)->excluding(self.getMember().getBinding())->prepend(self.getMember().getBinding())
   5 aql:newContainer.oclIsKindOf(ui::Tabular) and element.oclIsKindOf(ui::Column) and newContainer == element.eContainer()
   5 aql:if candidate.oclIsKindOf(structure::RelationFeature) then candidate.oclAsType(structure::RelationFeature).getSimpleDisplayLabel() else '' endif
   4 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).addDataColumn(attr.oclAsType(structure::DataFeature))
   4 aql:self.oclIsKindOf(ui::TabularReferenceField) and self.oclAsType(ui::TabularReferenceField).relationFeature.getMember().target.table <> null
   4 aql:self.oclAsType(ui::TransferObjectForm)
   4 aql:self.oclAsType(structure::RelationFeatureReference).getMember().getDescription()
   4 aql:self.oclAsType(operation::OperationReference).getMember().input
   4 aql:self.oclAsType(operation::OperationReference).getMember().getDescription()
   4 aql:self.getMember().getQueryDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   4 aql:self.getMember().getDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   4 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableAttributes()->select(a | not a.isQuery)->select(e | e.oclAsType(structure::DataMember).dataType == self.getMember().dataType)->sortedBy(e | e.name)->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   4 aql:operation.oclIsKindOf(operation::Operation)
   4 aql:not self.getMember().isQuery and self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType)
   4 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).minValueBy else null endif
   4 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).maxValueBy else null endif
   4 aql:if candidate.oclIsKindOf(structure::DataMember) then candidate.getDisplayLabel() else '' endif
   4 aql:candidate.oclAsType(namespace::NamedElement).getFQName()
   3 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getColumnsOwner().getAllAttributes()->select(e |  not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).columns.oclAsType(ui::DataColumn).dataFeature.getMember()->excludes(e))
   3 aql:views->size() == 1 and views->first().target.oclIsKindOf(operation::Operation)
   3 aql:self.oclIsTypeOf(ui::DataColumn) and self.sort == ui::ColumnSort::DESC
   3 aql:self.oclIsTypeOf(ui::DataColumn) and self.sort == ui::ColumnSort::ASC
   3 aql:self.oclIsTypeOf(ui::DataColumn) and self.dataFeature.oclIsKindOf(structure::InheritedDataFeatureReference)
   3 aql:self.oclIsTypeOf(structure::TransferObjectType) and self.isMapped()
   3 aql:self.oclIsKindOf(ui::Container) or self.oclIsKindOf(ui::SwitchView)
   3 aql:self.oclAsType(ui::MenuItemOperation)
   3 aql:self.oclAsType(structure::RelationFeatureReference).getMember().moveUp()
   3 aql:self.oclAsType(structure::RelationFeatureReference).getMember().moveDown()
   3 aql:self.oclAsType(structure::RelationFeature).target <> null
   3 aql:self.oclAsType(structure::EntityType)
   3 aql:self.oclAsType(operation::OperationReference).getMember().output
   3 aql:self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType)
   3 aql:self.getMember().eContainer().oclIsTypeOf(structure::EntityType)
   3 aql:self.getAllInstancesOf(type::Primitive)->sortedBy(t | t.oclAsType(namespace::NamedElement).getFQName())
   3 aql:self.eContainer().oclAsType(structure::TransferObjectType).getFQName()
   3 aql:oldSemanticContainer.oclIsTypeOf(structure::TransferObjectType)
   3 aql:oldSemanticContainer.oclIsTypeOf(structure::EntityType)
   3 aql:newSemanticContainer.oclAsType(structure::TransferObjectType)
   3 aql:if self.oclAsType(structure::RelationFeatureReference).isEnabled() then self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::TwoWayRelationMember).partner else self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::TwoWayRelationMember).partner.inherited endif
   3 aql:feature.oclIsKindOf(operation::Operation)
   3 aql:containerNamespace.oclAsType(namespace::Namespace)
   3 aql:container.oclAsType(structure::TransferObjectType)
   3 aql:container.oclAsType(structure::EntityType)
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getFiltersOwner().getAllAttributes()->select(e |  not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).filters.oclAsType(ui::DataFilter).dataFeature.getMember()->excludes(e))
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).addDataFilter(attr.oclAsType(structure::DataFeature))
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Container).addTabularReferenceField(feature.oclAsType(structure::RelationFeature))
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Container).addOperationForm(feature.oclAsType(operation::Operation))
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Container).addDataField(feature.oclAsType(structure::DataFeature))
   2 aql:views->size() == 1 and views->first().target.oclIsKindOf(structure::RelationFeature)
   2 aql:views->size() == 1 and views->first().target.oclIsKindOf(structure::DataFeature)
   2 aql:transferObjectView.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).copyColumns()
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).availableOperationsForTableRow()
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).availableOperationsForTable()
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).availableBulkOperationsForTable()
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).addOperationFormToTableRowActions(operation)
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).addOperationFormToTableActions(operation, true)
   2 aql:transferObjectTable.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).addOperationFormToTableActions(operation, false)
   2 aql:superType.oclAsType(structure::TransferObjectType).purifyTransferObject()
   2 aql:self.setNamespace(newSemanticContainer.oclAsType(namespace::Namespace))
   2 aql:self.oclIsTypeOf(ui::TextField)
   2 aql:self.oclIsTypeOf(ui::TableOperation)
   2 aql:self.oclIsTypeOf(ui::TabBar)
   2 aql:self.oclIsTypeOf(ui::Stepper)
   2 aql:self.oclIsTypeOf(ui::Placeholder)
   2 aql:self.oclIsTypeOf(ui::MenuItemOperation)
   2 aql:self.oclIsTypeOf(ui::Icon)
   2 aql:self.oclIsTypeOf(ui::Group)
   2 aql:self.oclIsTypeOf(ui::Divider)
   2 aql:self.oclIsTypeOf(ui::DataFilter) and self.dataFeature.oclIsKindOf(structure::InheritedDataFeatureReference)
   2 aql:self.oclIsTypeOf(ui::ActionButton)
   2 aql:self.oclIsTypeOf(structure::TwoWayRelationMember) and self.lower > 0
   2 aql:self.oclIsTypeOf(structure::TwoWayRelationMember) and self.lower == 0
   2 aql:self.oclIsTypeOf(structure::TwoWayRelationMember)
   2 aql:self.oclIsTypeOf(structure::TransferObjectType) and not self.isMapped()
   2 aql:self.oclIsTypeOf(structure::OneWayRelationMember)
   2 aql:self.oclIsKindOf(ui::Component)
   2 aql:self.oclIsKindOf(operation::Operation)
   2 aql:self.oclIsKindOf(operation::InheritedOperationReference)
   2 aql:self.oclAsType(ui::TableOperation).operationForm.oclAsType(ui::OperationForm)
   2 aql:self.oclAsType(ui::Group)
   2 aql:self.oclAsType(ui::Filter).getDisplayLabel()
   2 aql:self.oclAsType(ui::Container).components->select(e | true)
   2 aql:self.oclAsType(type::BinaryType)
   2 aql:self.oclAsType(structure::RelationFeatureReference).getMember().oclAsType(structure::RelationFeature)
   2 aql:self.oclAsType(structure::QueryFeature).getQueryDisplayLabel()
   2 aql:self.oclAsType(structure::QueryFeature).getDescription()
   2 aql:self.oclAsType(structure::Generalization)
   2 aql:self.oclAsType(structure::DataFeatureReference).getMember().moveUp()
   2 aql:self.oclAsType(structure::DataFeatureReference).getMember().moveDown()
   2 aql:self.oclAsType(operation::Parameter).target <> null and self.oclAsType(operation::Parameter).isUniqueName() and self.oclAsType(operation::Parameter).name <> ''
   2 aql:self.oclAsType(operation::OperationReference).isEnabled()
   2 aql:self.oclAsType(operation::Operation).deleteOperation()
   2 aql:self.oclAsType(namespace::NamedElement).getFQName()
   2 aql:self.oclAsType(namespace::NamedElement)
   2 aql:self.oclAsType(accesspoint::Claim).attribute <> null
   2 aql:self.oclAsType(accesspoint::Claim)
   2 aql:self.getMember().getSimpleDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   2 aql:self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   2 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getAllSubClasses()
   2 aql:not self.getMember().isQuery and self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::OneWayRelationMember)
   2 aql:not self.getMember().isQuery and self.getMember().eContainer().oclIsTypeOf(structure::EntityType)
   2 aql:not self.eContainer().oclIsKindOf(ui::TableOperation)
   2 aql:newValue.oclAsType(ecore::EEnumLiteral).instance
   2 aql:newContainer.oclIsKindOf(ui::Tabular) and element.oclIsKindOf(ui::Filter) and newContainer == element.eContainer()
   2 aql:newContainer.oclIsKindOf(ui::SwitchView) and element.oclIsTypeOf(ui::Group)
   2 aql:newContainer.oclIsKindOf(ui::SwitchView)
   2 aql:newContainer.oclIsKindOf(ui::Container) and element.oclIsKindOf(ui::Component)
   2 aql:newContainer.oclIsKindOf(ui::Container)
   2 aql:newContainer.oclAsType(ui::SwitchView)
   2 aql:newContainer.oclAsType(ui::Container)
   2 aql:if view <> null and view.eContainer() <> null and view.eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.name else self.name endif
   2 aql:if self.oclIsKindOf(ui::TabularReferenceField) then self.oclAsType(ui::TabularReferenceField).getVisibleColumns() else null endif
   2 aql:if self.oclIsKindOf(namespace::Namespace) then self.oclAsType(namespace::Namespace).elements else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(structure::TransferObjectType) then Sequence{self.oclAsType(structure::TransferObjectType).view, self.oclAsType(structure::TransferObjectType).form} else null endif endif endif
   2 aql:feature.oclIsKindOf(structure::RelationFeature)
   2 aql:feature.oclIsKindOf(structure::DataFeature)
   2 aql:element.oclAsType(structure::RelationFeature).deleteRelation()
   2 aql:element.oclAsType(structure::OneWayRelationMember)
   2 aql:element.oclAsType(structure::EntityType)
   2 aql:element.oclAsType(structure::DataMember).purifyAttribute()
   2 aql:element.oclAsType(structure::DataFeature).deleteAttribute()
   2 aql:element.oclAsType(operation::Operation)
   2 aql:copiedElement.oclAsType(structure::TransferObjectType)
   2 aql:copiedElement.oclAsType(structure::DataMember)
   2 aql:container.oclIsKindOf(ui::Container)
   2 aql:candidate.oclAsType(ecore::EEnumLiteral).name
   2 aql: operation.oclIsKindOf(operation::Operation)
   1 aql:views.target.oclAsType(structure::TransferObjectType).relations.target
   1 aql:views.target.oclAsType(structure::TransferObjectType).mapping.target
   1 aql:views.target.oclAsType(structure::TransferObjectType).getSuperClasses()
   1 aql:views.target.oclAsType(structure::TransferObjectType).getMappableRelations()
   1 aql:views.target.oclAsType(structure::TransferObjectType).getMappableOperations()
   1 aql:views.target.oclAsType(structure::TransferObjectType).getMappableAttributes()
   1 aql:views.target.oclAsType(structure::TransferObjectType).eInverse()->select(r | r.oclIsKindOf(structure::RelationFeature)).eContainer()
   1 aql:views.target.oclAsType(structure::TransferObjectType).eInverse()->select(e | e.oclIsTypeOf(structure::Generalization)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).relations.target
   1 aql:views.target.oclAsType(structure::EntityType).getSuperClasses()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(r | r.oclIsKindOf(structure::RelationFeature)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(o | o.oclIsTypeOf(structure::Mapping)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(e | e.oclIsTypeOf(structure::Generalization)).eContainer()
   1 aql:views.target.oclAsType(structure::Class)
   1 aql:views.target->exists(i | i.oclIsTypeOf(structure::EntityType))
   1 aql:views.target->exists(i | i.oclIsKindOf(structure::TransferObjectType))
   1 aql:views.target->exists(i | i.oclIsKindOf(namespace::Namespace))
   1 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getColumnsOwner().getAllAttributes()->select(e | not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).columns.oclAsType(ui::DataColumn).dataFeature.getMember()->excludes(e))
   1 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::ActionGroup).addOperationFormToActionGroup(feature.oclAsType(operation::Operation))
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getMissingElementsFromView()->sortedBy(e | e.name)
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getMissingElementsFromForm()->sortedBy(e | e.name)
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getAllOperations()->select(e | not views.oclAsType(tree::DTreeItem).target.oclAsType(ui::VisualElement).getRoot().includesFeature(e))->sortedBy(e | e.name)
   1 aql:views->size() > 0 and views->forAll(o | o.target.oclIsKindOf(structure::Class))
   1 aql:views->size() == 1 and views->first().target.oclIsKindOf(accesspoint::ActorType)
   1 aql:views->size() == 1 and self.getDiagramElementName(views->first()) == 'TransferObjectType' and self.oclAsType(structure::TransferObjectType).isMapped()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.oclAsType(structure::EntityType).getAllOperations()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.getAllRelations()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.getAllAttributes()
   1 aql:views->first().target.oclAsType(operation::Operation)
   1 aql:value.oclAsType(operation::Parameter).target.getFQName()
   1 aql:transferObjects->any(i | i.oclAsType(structure::TransferObjectType).mappedEntity == relation.target)
   1 aql:transferObjectView.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).copyFilters()
   1 aql:transferObjectForm.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).copyColumns()
   1 aql:transferObject.oclAsType(structure::TransferObjectType).mappedEntity.relations
   1 aql:transferObject.oclAsType(structure::TransferObjectType).createRelationBinding(relation)
   1 aql:transferObject.oclAsType(structure::TransferObjectType)
   1 aql:target.oclAsType(structure::TransferObjectType)
   1 aql:sourceMeaure.oclAsType(measure::Measure).units
   1 aql:source.oclAsType(structure::TransferObjectType).purifyTransferObject()
   1 aql:source.memberType == structure::MemberType::MAPPED and source.binding.oclIsTypeOf(structure::TwoWayRelationMember) and source.binding.oclAsType(structure::TwoWayRelationMember).primary
   1 aql:self.setNamespace(newValue.oclAsType(namespace::Namespace))
   1 aql:self.oclIsTypeOf(ui::TransferObjectView)
   1 aql:self.oclIsTypeOf(ui::TransferObjectForm)
   1 aql:self.oclIsTypeOf(ui::TabularReferenceField) and self.relationFeature.getMember().isComposition()
   1 aql:self.oclIsTypeOf(ui::TabularReferenceField) and self.isTable()
   1 aql:self.oclIsTypeOf(ui::TabularReferenceField) and self.isButton()
   1 aql:self.oclIsTypeOf(ui::TabularReferenceField) and not self.relationFeature.getMember().isComposition()
   1 aql:self.oclIsTypeOf(ui::OperationForm)
   1 aql:self.oclIsTypeOf(ui::MenuItemGroup) or self.oclIsTypeOf(ui::MenuItemOperation)
   1 aql:self.oclIsTypeOf(ui::MenuItemGroup)
   1 aql:self.oclIsTypeOf(ui::DataField) and self.dataFeature.getMember().isReadOnly()
   1 aql:self.oclIsTypeOf(ui::DataField) and not self.dataFeature.getMember().isReadOnly()
   1 aql:self.oclIsTypeOf(ui::DataField)
   1 aql:self.oclIsTypeOf(ui::ActionGroup)
   1 aql:self.oclIsTypeOf(type::PasswordType) or self.oclIsTypeOf(type::DateType) or self.oclIsTypeOf(type::BooleanType) or self.oclIsTypeOf(type::CustomType)
   1 aql:self.oclIsTypeOf(type::NumericType)
   1 aql:self.oclIsTypeOf(structure::TransferObjectType) and self.getModel().advanced
   1 aql:self.oclIsTypeOf(structure::EntityType) and self.abstract
   1 aql:self.oclIsTypeOf(measure::Unit)
   1 aql:self.oclIsTypeOf(accesspoint::ActorType) and self.kind == accesspoint::ActorKind::SYSTEM
   1 aql:self.oclIsKindOf(ui::TabularReferenceField) and self.isTable()
   1 aql:self.oclIsKindOf(ui::SwitchView)
   1 aql:self.oclIsKindOf(ui::Container) and false
   1 aql:self.oclIsKindOf(ui::ActionGroup)
   1 aql:self.oclIsKindOf(structure::TransferObjectType) and self.isMapped()
   1 aql:self.oclIsKindOf(structure::TransferObjectType) and self.isAccesspoint()
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().reverseCascadeDelete
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) and self.getMember().oclAsType(structure::TwoWayRelationMember).partner.reverseCascadeDelete
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) and self.getMember().oclAsType(structure::TwoWayRelationMember).partner.lower > 0
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().oclIsTypeOf(structure::OneWayRelationMember) and self.getMember().reverseCascadeDelete
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().oclIsKindOf(structure::RelationFeature) and not self.getMember().oclAsType(structure::RelationFeature).target.isMapped() and self.getMember().memberType <> structure::MemberType::TRANSIENT
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().memberType == structure::MemberType::MAPPED and self.getMember().getBinding().memberType == structure::MemberType::DERIVED
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().memberType == structure::MemberType::MAPPED and not self.getMember().isValidMapping()
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().memberType == structure::MemberType::MAPPED
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().memberType == structure::MemberType::DERIVED
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().lower > 0
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().isComposition() and not self.getMember().isAssociation()
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and self.getMember().isAggregation() and not self.getMember().isComposition()
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and not self.getMember().isComposition() and (self.getMember().isAssociation() or self.getMember().isAggregation()) and (self.getMember().memberType == structure::MemberType::STORED or (self.getMember().memberType == structure::MemberType::MAPPED and self.getMember().getBinding().memberType == structure::MemberType::STORED))
   1 aql:self.oclIsKindOf(structure::RelationFeatureReference) and not self.getMember().isAggregation() and self.isComposition()
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().required
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().memberType == structure::MemberType::TRANSIENT and self.getMember().required
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().memberType == structure::MemberType::TRANSIENT and not self.getMember().required
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().memberType == structure::MemberType::STORED and self.getMember().identifier and self.getMember().required
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().memberType == structure::MemberType::STORED and self.getMember().identifier and not self.getMember().required
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().memberType == structure::MemberType::MAPPED and not self.getMember().isValidMapping()
   1 aql:self.oclIsKindOf(structure::DataFeatureReference) and self.getMember().isReadOnly()
   1 aql:self.oclIsKindOf(operation::OperationReference) and self.getMember().operationType == operation::OperationType::STATIC and self.getMember().initializer
   1 aql:self.oclIsKindOf(operation::OperationReference) and self.getMember().operationType == operation::OperationType::STATIC
   1 aql:self.oclIsKindOf(operation::OperationReference) and self.getMember().operationType == operation::OperationType::MAPPED and not self.getMember().isValidMapping()
   1 aql:self.oclIsKindOf(operation::OperationReference) and self.getMember().operationType == operation::OperationType::ABSTRACT
   1 aql:self.oclIsKindOf(namespace::NamespaceElement)
   1 aql:self.oclIsKindOf(accesspoint::Access) and not self.target.isMapped()
   1 aql:self.oclAsType(ui::VisualElement).getDisplayLabel() + ' {read-only}'
   1 aql:self.oclAsType(ui::VisualElement).getDisplayLabel() + ' {create, delete}'
   1 aql:self.oclAsType(ui::VisualElement).getDisplayLabel() + ' {add, remove}'
   1 aql:self.oclAsType(ui::MenuItem).moveUp()
   1 aql:self.oclAsType(ui::MenuItem).moveDown()
   1 aql:self.oclAsType(ui::Filter).moveUp()
   1 aql:self.oclAsType(ui::Filter).moveDown()
   1 aql:self.oclAsType(ui::Filter)
   1 aql:self.oclAsType(ui::DataFilter).row > 0
   1 aql:self.oclAsType(ui::DataFilter).col > 0
   1 aql:self.oclAsType(ui::DataFilter).col <= 12
   1 aql:self.oclAsType(ui::DataField)
   1 aql:self.oclAsType(ui::Component).row > 0
   1 aql:self.oclAsType(ui::Component).moveUp()
   1 aql:self.oclAsType(ui::Component).moveDown()
   1 aql:self.oclAsType(ui::Component).col > 0
   1 aql:self.oclAsType(ui::Component).col <= 12
   1 aql:self.oclAsType(ui::Column).moveUp()
   1 aql:self.oclAsType(ui::Column).moveDown()
   1 aql:self.oclAsType(type::TimestampType)
   1 aql:self.oclAsType(structure::TwoWayRelationMember).replaceTwoWayRelation()
   1 aql:self.oclAsType(structure::TransferObjectType).operations
   1 aql:self.oclAsType(structure::TransferObjectType).mapping
   1 aql:self.oclAsType(structure::TransferObjectType).getDescription()
   1 aql:self.oclAsType(structure::TransferObjectType).getAllRelationReferences().getMember()
   1 aql:self.oclAsType(structure::TransferObjectType).createRelationBinding(relation.oclAsType(structure::RelationFeature))
   1 aql:self.oclAsType(structure::TransferObjectType).createRelationBinding(relation)
   1 aql:self.oclAsType(structure::TransferObjectType).createOperationBinding(operation.oclAsType(operation::Operation))
   1 aql:self.oclAsType(structure::TransferObjectType).createOperationBinding(operation)
   1 aql:self.oclAsType(structure::TransferObjectType).createAttributeBinding(attr.oclAsType(structure::DataFeature))
   1 aql:self.oclAsType(structure::TransferObjectType).createAttributeBinding(attr)
   1 aql:self.oclAsType(structure::RelationFeatureReference)
   1 aql:self.oclAsType(structure::RelationFeature).moveUp()
   1 aql:self.oclAsType(structure::RelationFeature).moveDown()
   1 aql:self.oclAsType(structure::OneWayRelationMember).replaceOneWayRelation()
   1 aql:self.oclAsType(structure::EntityType).setEntityAbstract(newValue)
   1 aql:self.oclAsType(structure::EntityType).getDescription()
   1 aql:self.oclAsType(structure::DataFeature).moveUp()
   1 aql:self.oclAsType(structure::DataFeature).moveDown()
   1 aql:self.oclAsType(operation::OperationReference).getMember().moveUp()
   1 aql:self.oclAsType(operation::OperationReference).getMember().moveDown()
   1 aql:self.oclAsType(operation::Operation).moveUp()
   1 aql:self.oclAsType(operation::Operation).moveDown()
   1 aql:self.oclAsType(operation::Operation).faults
   1 aql:self.oclAsType(operation::Operation)
   1 aql:self.oclAsType(namespace::NamespaceElement)
   1 aql:self.oclAsType(namespace::NamedElement).name
   1 aql:self.oclAsType(namespace::Annotation)
   1 aql:self.oclAsType(measure::DurationUnit)
   1 aql:self.oclAsType(diagram::DDiagramElement).getMapping().name <> 'RelationCompartment' and self.oclAsType(diagram::DDiagramElement).getMapping().name <> 'TransferRelationCompartment'
   1 aql:self.oclAsType(diagram::DDiagramElement).getMapping().name <> 'QueryCompartment' and self.oclAsType(diagram::DDiagramElement).getMapping().name <> 'TransferQueryCompartment'
   1 aql:self.oclAsType(accesspoint::ActorType).getAccessibleTransferObjects()
   1 aql:self.oclAsType(accesspoint::Access).getterExpression
   1 aql:self.isEnabled() and not self.getMember().target.isAbstract() and not self.getMember().oclAsType(structure::OneWayRelationMember).isDerived()
   1 aql:self.getRoot().eContainer().getAllAttributes()->select(a | a.dataType.oclIsKindOf(type::BooleanType))
   1 aql:self.getModel().advanced and self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   1 aql:self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   1 aql:self.getMember().oclAsType(structure::OneWayRelationMember).getterExpression
   1 aql:self.getMember().getDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(structure::TransferObjectType).name
   1 aql:self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType) and self.getMember().operationType == operation::OperationType::MAPPED
   1 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).mapping.target.oclAsType(structure::EntityType).getAllOperations()->select(o | o.isOperationCompatible(self.getMember()))->sortedBy(o | o.name).name->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   1 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).isMapped() and self.getMember().output <> null
   1 aql:self.getMember().eContainer().oclAsType(structure::Class).getAllSubClasses()
   1 aql:self.getMappableRelations()->includes(element.oclAsType(structure::RelationFeatureReference).getMember())
   1 aql:self.getMappableOperations()->includes(element.oclAsType(operation::OperationReference).getMember())
   1 aql:self.getMappableAttributes()->includes(element.oclAsType(structure::DataFeatureReference).getMember())
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | o.oclAsType(structure::TransferObjectType).isAccesspoint())
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | not o.oclAsType(structure::TransferObjectType).isAccesspoint())->union(self.getAllInstancesOf(namespace::Namespace))
   1 aql:self.getAllInstancesOf(namespace::Namespace)->excluding(self)->select(i | self.eAllContents()->excludes(i))->sortedBy(i | i.oclAsType(namespace::NamedElement).getFQName())
   1 aql:self.eContainer().oclIsTypeOf(structure::TransferObjectType) and (self.getMember().operationType == operation::OperationType::STATIC or self.getMember().operationType == operation::OperationType::INSTANCE)
   1 aql:self.eContainer().oclAsType(accesspoint::ActorType).principal.getAllAttributes().oclAsType(structure::DataMember)
   1 aql:self.eContainer().oclAsType(accesspoint::ActorType).principal.getAllAttributes()->first()
   1 aql:self.eClass().getEStructuralFeature('unitType').oclAsType(ecore::EAttribute).eType.oclAsType(ecore::EEnum).getEEnumLiteralByLiteral(self.unitType.toString())
   1 aql:self.eClass().getEStructuralFeature('unitType').oclAsType(ecore::EAttribute).eType.oclAsType(ecore::EEnum).eLiterals
   1 aql:self.eClass().getEStructuralFeature('baseUnit').oclAsType(ecore::EAttribute).eType.oclAsType(ecore::EEnum).getEEnumLiteralByLiteral(self.baseUnit.toString())
   1 aql:self.eClass().getEStructuralFeature('baseUnit').oclAsType(ecore::EAttribute).eType.oclAsType(ecore::EEnum).eLiterals
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::TimestampType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::TimeType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::StringType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::NumericType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::EnumerationType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::DateType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::BooleanType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(type::BinaryType)
   1 aql:self.dataFeature.getMember().dataType.oclIsTypeOf(measure::MeasuredType)
   1 aql:self.createRelationBinding(element.oclAsType(structure::RelationFeatureReference).getMember())
   1 aql:self.createOperationBinding(element.oclAsType(operation::OperationReference).getMember())
   1 aql:self.createAttributeBinding(element.oclAsType(structure::DataFeatureReference).getMember())
   1 aql:self.binding.oclAsType(structure::TwoWayRelationMember).partner.eInverse('binding')->select(r | r.eContainer() == self.target and r.target == self.eContainer())
   1 aql:operation.operationType <> operation::OperationType::STATIC and not self.oclAsType(structure::TransferObjectType).hasOperationBinding(operation)
   1 aql:object.oclIsTypeOf(structure::TransferObjectType)
   1 aql:object.oclIsTypeOf(structure::EntityType)
   1 aql:not self.oclIsTypeOf(ui::MenuItemGroup) and not self.oclIsTypeOf(ui::MenuItemOperation)
   1 aql:not self.oclAsType(type::Primitive).isReferred()
   1 aql:not self.oclAsType(structure::TransferObjectType).hasRelationBinding(relation)
   1 aql:not self.oclAsType(structure::TransferObjectType).hasAttributeBinding(attr)
   1 aql:not self.getMember().isQuery and self.getModel().advanced and self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::OneWayRelationMember)
   1 aql:not self.getMember().isQuery and self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType) and self.getMember().memberType <> structure::MemberType::TRANSIENT
   1 aql:not self.getColumn().dataFeature.getMember().dataType.oclIsKindOf(type::BinaryType) 
   1 aql:newValue.oclAsType(operation::Operation).name
   1 aql:newContainer.oclIsKindOf(ui::ActionGroup) and element.oclIsKindOf(ui::OperationForm)
   1 aql:newContainer.oclIsKindOf(ui::ActionGroup)
   1 aql:newContainer.oclAsType(ui::ActionGroup)
   1 aql:input.context().semanticDecorator().eContainer().eContainer().target.oclAsType(structure::TransferObjectType)
   1 aql:input.context().semanticDecorator().eContainer().eContainer().target.oclAsType(structure::EntityType)
   1 aql:if view <> null and view.eContainer() <> null and view.eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.getDisplayLabel() else self.getDisplayLabel() endif
   1 aql:if view <> null and view.eContainer() <> null and view.eContainer().eContainer().oclAsType(viewpoint::DSemanticDecorator).target <> self.eContainer() then '(...)::' + self.getDisplayLabel() else self.getDisplayLabel() endif
   1 aql:if self.oclIsTypeOf(accesspoint::ActorType) then self.menuItems->select(m | m.menuGroup == null) else self.menuItems endif
   1 aql:if self.oclIsKindOf(ui::Widget) then self.oclAsType(ui::Widget).requiredBy else null endif
   1 aql:if self.oclIsKindOf(ui::TabularReferenceField) then self.oclAsType(ui::TabularReferenceField).getVisibleFilters() else null endif
   1 aql:if self.oclIsKindOf(ui::Component) then self.oclAsType(ui::Component).hiddenBy else if self.oclIsKindOf(ui::MenuItem) then self.oclAsType(ui::MenuItem).hiddenBy else null endif endif
   1 aql:if self.oclIsKindOf(ui::Component) then self.oclAsType(ui::Component).enabledBy else if self.oclIsKindOf(ui::MenuItem) then self.oclAsType(ui::MenuItem).enabledBy else null endif endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.target.getFQName() else '' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.getUpperLabel() else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) then self.getLowerLabel() else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.updateable else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.deleteable else 'N/A' endif
   1 aql:if self.oclIsKindOf(structure::RelationFeature) and self.target.isMapped() then self.createable else 'N/A' endif
   1 aql:if self.oclIsKindOf(namespace::Namespace) then self.oclAsType(namespace::Namespace).elements else null endif
   1 aql:if self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) then self.getMember().oclAsType(structure::TwoWayRelationMember).partner.getLineDisplayLabel() else null endif
   1 aql:if self.getMember().oclIsTypeOf(structure::TwoWayRelationMember) then Sequence{self, self.getMember().oclAsType(structure::TwoWayRelationMember).partner} else self endif
   1 aql:if self.getMember().eContainer().mapping.target.oclAsType(structure::EntityType).getOperationReferenceByName(candidate) <> null then self.getMember().eContainer().mapping.target.oclAsType(structure::EntityType).getOperationReferenceByName(candidate).getMember().getDisplayLabel() else candidate endif
   1 aql:if lineSemantic.oclIsTypeOf(measure::DurationUnit) then lineSemantic.unitType else '' endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else null endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(ui::SwitchView) then self.oclAsType(ui::SwitchView).tabs else null endif endif endif
   1 aql:if containerView.oclIsTypeOf(tree::DTree) then self else if self.oclIsKindOf(ui::Container) then self.oclAsType(ui::Container).components else if self.oclIsKindOf(ui::SwitchView) then self.oclAsType(ui::SwitchView).tabs else if self.oclIsKindOf(ui::ActionGroup) then self.oclAsType(ui::ActionGroup).actions else null endif endif endif endif
   1 aql:if candidate.oclIsKindOf(accesspoint::Access) then candidate.oclAsType(accesspoint::Access).getDisplayLabel() else '' endif
   1 aql:i.target.oclAsType(namespace::NamespaceElement).setNamespace(newContainer.oclAsType(namespace::Namespace))
   1 aql:elementView.eContainer().target.oclAsType(structure::TransferObjectType)
   1 aql:elementView.eContainer().target.oclAsType(structure::EntityType)
   1 aql:element.oclIsTypeOf(tree::DTreeItem)
   1 aql:element.oclIsTypeOf(measure::Measure)
   1 aql:element.oclAsType(structure::TwoWayRelationMember).partner
   1 aql:element.oclAsType(structure::TwoWayRelationMember)
   1 aql:element.oclAsType(structure::RelationFeature).purifyRelation()
   1 aql:element.oclAsType(structure::Class).updateable and element.oclAsType(structure::TransferObjectType).isMapped()
   1 aql:element.oclAsType(structure::Class).deleteable and element.oclAsType(structure::TransferObjectType).isMapped()
   1 aql:element.oclAsType(structure::Class).createable and element.oclAsType(structure::TransferObjectType).isMapped()
   1 aql:element.oclAsType(operation::Operation).operationType == operation::OperationType::MAPPED implies newSemanticContainer.oclAsType(structure::Class).isMapped()
   1 aql:element.oclAsType(namespace::Package).deletePackage()
   1 aql:element.oclAsType(accesspoint::Access)
   1 aql:currentSelection.oclAsType(structure::TransferObjectType).showConfirmDialog('This will add a new operation to ' + currentSelection.oclAsType(structure::TransferObjectType).getFQName() + '.')
   1 aql:currentSelection.oclAsType(structure::TransferObjectType).overrideOperation(self)
   1 aql:currentSelection.oclAsType(structure::EntityType).showConfirmDialog('This will add a new operation to ' + currentSelection.oclAsType(structure::EntityType).getFQName() + '.')
   1 aql:currentSelection.oclAsType(structure::EntityType).overrideOperation(self)
   1 aql:copiedElement.oclIsTypeOf(type::EnumerationType)
   1 aql:copiedElement.oclIsTypeOf(structure::TransferObjectType)
   1 aql:copiedElement.oclIsTypeOf(structure::OneWayRelationMember) and copiedElement.target <> null and (copiedElement.memberType == structure::MemberType::STORED or copiedElement.memberType == structure::MemberType::DERIVED)
   1 aql:copiedElement.oclIsTypeOf(structure::OneWayRelationMember) and copiedElement.memberType <> structure::MemberType::STORED
   1 aql:copiedElement.oclIsTypeOf(structure::EntityType)
   1 aql:copiedElement.oclIsTypeOf(structure::DataMember) and copiedElement.memberType <> structure::MemberType::STORED
   1 aql:copiedElement.oclIsTypeOf(structure::DataMember) and (copiedElement.memberType == structure::MemberType::STORED or copiedElement.memberType == structure::MemberType::DERIVED)
   1 aql:copiedElement.oclIsTypeOf(operation::Operation) and copiedElement.operationType <> operation::OperationType::MAPPED
   1 aql:copiedElement.oclIsTypeOf(operation::Operation) and (copiedElement.operationType == operation::OperationType::MAPPED or copiedElement.operationType == operation::OperationType::STATIC or copiedElement.operationType == operation::OperationType::INSTANCE)
   1 aql:copiedElement.oclIsKindOf(structure::TransferObjectType)
   1 aql:copiedElement.oclIsKindOf(structure::Class)
   1 aql:copiedElement.oclAsType(type::EnumerationType)
   1 aql:copiedElement.oclAsType(structure::EntityType)
   1 aql:copiedElement.oclAsType(structure::Class)
   1 aql:container.oclAsType(namespace::Namespace)
   1 aql:candidate.oclAsType(structure::DataMember).getFQName()
   1 aql:(preSource.oclIsTypeOf(structure::EntityType) implies preTarget.oclIsTypeOf(structure::EntityType))

## 5. Collection Operations (Migrate complex chains)
select, collect, sortedBy, filter operations.

  13 aql:views->first().target
  12 aql:precedingSiblings->size() + 1
  12 aql:precedingSiblings->size()
   6 aql:views->size() == 1 and self.oclIsTypeOf(structure::TransferObjectType) and self.isMapped()
   6 aql:selection->size() == 1
   6 aql:selection->first()
   5 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableRelations()->select(e | e.oclAsType(structure::RelationFeature).lower == self.getMember().lower and e.oclAsType(structure::RelationFeature).upper == self.getMember().upper and e.oclAsType(structure::RelationFeature).target == self.getMember().target.oclAsType(structure::TransferObjectType).mapping.target)->sortedBy(e | e.name)->excluding(self.getMember().getBinding())->prepend(self.getMember().getBinding())
   5 aql:self.columns->indexOf(element) <= precedingSiblings->size()
   4 aql:views->size() == 1 and self.getDiagramElementName(views->first()) == 'EntityType'
   4 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableAttributes()->select(a | not a.isQuery)->select(e | e.oclAsType(structure::DataMember).dataType == self.getMember().dataType)->sortedBy(e | e.name)->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   3 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getColumnsOwner().getAllAttributes()->select(e |  not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).columns.oclAsType(ui::DataColumn).dataFeature.getMember()->excludes(e))
   3 aql:views->size() == 1 and views->first().target.oclIsKindOf(operation::Operation)
   3 aql:views->size() == 1 and self.getDiagramElementName(views->first()) == 'TransferObjectType'
   3 aql:self.getAllInstancesOf(type::Primitive)->sortedBy(t | t.oclAsType(namespace::NamedElement).getFQName())
   3 aql:self.eInverse(table::DTable)->size() == 0
   2 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getFiltersOwner().getAllAttributes()->select(e |  not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).filters.oclAsType(ui::DataFilter).dataFeature.getMember()->excludes(e))
   2 aql:views->size() == 1 and views->first().target.oclIsKindOf(structure::RelationFeature)
   2 aql:views->size() == 1 and views->first().target.oclIsKindOf(structure::DataFeature)
   2 aql:self.tabs->includes(element) and self.tabs->indexOf(element) <= precedingSiblings->size()
   2 aql:self.showMessageDialog('Missing features added to the following elements\' representations:\n\n' + selectedElements->collect(i | i.getFQName() + '\n'))
   2 aql:self.relations->select(r | not r.isQuery)
   2 aql:self.oclAsType(ui::Container).components->select(e | true)
   2 aql:self.getAllInheritedRelationReferences()->select(r | not r.getMember().isQuery)
   2 aql:self.getAllInheritedRelationReferences()->select(f | f.getMember().isQuery)
   2 aql:self.getAllInheritedAttributeReferences()->select(f | f.getMember().isQuery)
   2 aql:self.getAllInheritedAttributeReferences()->select(a | not a.getMember().isQuery)
   2 aql:self.filters->indexOf(element) <= precedingSiblings->size()
   2 aql:self.components->includes(element) and self.components->indexOf(element) <= precedingSiblings->size()
   1 aql:views.target.oclAsType(structure::TransferObjectType).eInverse()->select(r | r.oclIsKindOf(structure::RelationFeature)).eContainer()
   1 aql:views.target.oclAsType(structure::TransferObjectType).eInverse()->select(e | e.oclIsTypeOf(structure::Generalization)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(r | r.oclIsKindOf(structure::RelationFeature)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(o | o.oclIsTypeOf(structure::Mapping)).eContainer()
   1 aql:views.target.oclAsType(structure::EntityType).eInverse()->select(e | e.oclIsTypeOf(structure::Generalization)).eContainer()
   1 aql:views.target->filter(structure::TransferObjectType)->asOrderedSet()
   1 aql:views.target->filter(structure::EntityType)->asOrderedSet()
   1 aql:views.target->exists(i | i.oclIsTypeOf(structure::EntityType))
   1 aql:views.target->exists(i | i.oclIsKindOf(structure::TransferObjectType))
   1 aql:views.target->exists(i | i.oclIsKindOf(namespace::Namespace))
   1 aql:views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).getColumnsOwner().getAllAttributes()->select(e | not e.isQuery)->select(e | views.oclAsType(tree::DTreeItem).target.oclAsType(ui::Tabular).columns.oclAsType(ui::DataColumn).dataFeature.getMember()->excludes(e))
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getMissingElementsFromView()->sortedBy(e | e.name)
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getMissingElementsFromForm()->sortedBy(e | e.name)
   1 aql:views.oclAsType(tree::DTreeItem).target.eContainerOrSelf(structure::TransferObjectType).getAllOperations()->select(e | not views.oclAsType(tree::DTreeItem).target.oclAsType(ui::VisualElement).getRoot().includesFeature(e))->sortedBy(e | e.name)
   1 aql:views->size() > 0 and views->forAll(o | o.target.oclIsKindOf(structure::Class))
   1 aql:views->size() == 1 and views->first().target.oclIsKindOf(accesspoint::ActorType)
   1 aql:views->size() == 1 and self.getDiagramElementName(views->first()) == 'TransferObjectType' and self.oclAsType(structure::TransferObjectType).isMapped()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.oclAsType(structure::EntityType).getAllOperations()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.getAllRelations()
   1 aql:views->first().target.oclAsType(structure::TransferObjectType).mapping.target.getAllAttributes()
   1 aql:views->first().target.oclAsType(operation::Operation)
   1 aql:views->first().target.getModel()
   1 aql:views->first().target.getAllInstancesOf(namespace::Namespace)
   1 aql:transferObjects->any(i | i.oclAsType(structure::TransferObjectType).mappedEntity == relation.target)
   1 aql:self.units->select(u | u.rateDividend == u.rateDivisor)->first().name + ' (' + self.units->select(u | u.rateDividend == u.rateDivisor)->first().symbol + ')'
   1 aql:self.relations->filter(structure::TwoWayRelationMember)
   1 aql:self.menuItems->select(m | m.menuGroup == null)
   1 aql:self.getRoot().eContainer().getAllAttributes()->select(a | a.dataType.oclIsKindOf(type::BooleanType))
   1 aql:self.getNamedMetaClasses()->sortedBy(c | c.instanceClassName).instanceClassName->prepend('')
   1 aql:self.getModel().mimeTypes->first()
   1 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).mapping.target.oclAsType(structure::EntityType).getAllOperations()->select(o | o.isOperationCompatible(self.getMember()))->sortedBy(o | o.name).name->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   1 aql:self.getApplicableAnnotations()->size() > 0
   1 aql:self.getApplicableAnnotations()->first()
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | o.oclAsType(structure::TransferObjectType).isAccesspoint())
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | not o.oclAsType(structure::TransferObjectType).isAccesspoint())->union(self.getAllInstancesOf(namespace::Namespace))
   1 aql:self.getAllInstancesOf(namespace::Namespace)->excluding(self)->select(i | self.eAllContents()->excludes(i))->sortedBy(i | i.oclAsType(namespace::NamedElement).getFQName())
   1 aql:self.eInverse(tree::DTree)->select(t | t.description.name == 'ModelTree')->size() == 0
   1 aql:self.eInverse(table::DTable)->select(t | t.description.name == 'MimeTypeTable')->size() == 0
   1 aql:self.eInverse(table::DTable)->select(t | t.description.name == 'DataTypeTable')->size() == 0
   1 aql:self.eInverse(table::DTable)->select(t | t.description.name == 'AnnotationTable')->size() == 0
   1 aql:self.eInverse(table::DTable)->select(t | t.description.name == 'Accesspoint Table')->size() == 0
   1 aql:self.eContainer().oclAsType(accesspoint::ActorType).principal.getAllAttributes()->first()
   1 aql:self.binding.oclAsType(structure::TwoWayRelationMember).partner.eInverse('binding')->select(r | r.eContainer() == self.target and r.target == self.eContainer())
   1 aql:self.attributes->select(a | not a.isQuery)
   1 aql:self.attributes->select(a | not a.getMember().isQuery)
   1 aql:self.actions->includes(element) and self.actions->indexOf(element) <= precedingSiblings->size()
   1 aql:preSource.units->size() > 0
   1 aql:if self.oclIsTypeOf(accesspoint::ActorType) then self.menuItems->select(m | m.menuGroup == null) else self.menuItems endif

## 6. Service Calls (Already migrated)
Direct method calls on model elements.

  37 aql:self.isEnabled()
  34 aql:self.getUniqueName()
  18 aql:self.getSimpleDisplayLabel()
  14 aql:self.getDisplayLabel()
  12 aql:self.getModel()
   8 aql:self.getModel().advanced
   8 aql:self.getMember().getSimpleDisplayLabel()
   7 aql:self.getMember().name
   7 aql:self.getMember().getLineDisplayLabel()
   7 aql:self.getMember().getDisplayLabel()
   7 aql:self.getFQName()
   5 aql:self.getUniqueName('attribute')
   5 aql:self.getUniqueName('action')
   5 aql:self.getMember().memberType == structure::MemberType::MAPPED and self.getMember().isReadOnly()
   5 aql:self.getMember().getBinding()
   5 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableRelations()->select(e | e.oclAsType(structure::RelationFeature).lower == self.getMember().lower and e.oclAsType(structure::RelationFeature).upper == self.getMember().upper and e.oclAsType(structure::RelationFeature).target == self.getMember().target.oclAsType(structure::TransferObjectType).mapping.target)->sortedBy(e | e.name)->excluding(self.getMember().getBinding())->prepend(self.getMember().getBinding())
   5 aql:self.getMember().binding
   4 aql:self.getMember().target
   4 aql:self.getMember().required
   4 aql:self.getMember().memberType == structure::MemberType::MAPPED
   4 aql:self.getMember().getQueryDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   4 aql:self.getMember().getDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   4 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getMappableAttributes()->select(a | not a.isQuery)->select(e | e.oclAsType(structure::DataMember).dataType == self.getMember().dataType)->sortedBy(e | e.name)->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   3 aql:self.getVisibleInheritedOperationReferences()
   3 aql:self.getSelectableOutputNavigationAccesses()
   3 aql:self.getSelectableMenuItemGroups()->prepend(null)
   3 aql:self.getModel().getElementByName(self.dataTypeName.replace('([^:]*)::', self.getModel().name + '::'))
   3 aql:self.getMember().memberType <> structure::MemberType::DERIVED
   3 aql:self.getMember().getterExpression
   3 aql:self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType)
   3 aql:self.getMember().eContainer().oclIsTypeOf(structure::EntityType)
   3 aql:self.getMember().eContainer()
   3 aql:self.getMember().defaultExpression
   3 aql:self.getMember()
   3 aql:self.getFilter()
   3 aql:self.getEffectiveLabel()
   3 aql:self.getBooleanDataMembers()->prepend(null)
   3 aql:self.getAllInstancesOf(type::Primitive)->sortedBy(t | t.oclAsType(namespace::NamedElement).getFQName())
   2 aql:self.isReadOnly()
   2 aql:self.isMapped()
   2 aql:self.isInlineEditable
   2 aql:self.isEnabled() and self.getMember().rangeType == structure::RangeType::DERIVED
   2 aql:self.isEnabled() and not self.getMember().isComposition() and self.getMember().upper == 1
   2 aql:self.isEffectiveAnonymous()
   2 aql:self.isComposition() and not self.isReadOnly() and self.lower > 0
   2 aql:self.isComposition() and not self.isReadOnly() and self.lower == 0
   2 aql:self.isAssociation() and self.isReadOnly()
   2 aql:self.isAggregation() and self.isReadOnly()
   2 aql:self.isAggregation() and not self.isReadOnly() and self.lower > 0
   2 aql:self.isAggregation() and not self.isReadOnly() and self.lower == 0
   2 aql:self.getUniqueName('LITERAL_' + self.ordinal)
   2 aql:self.getTimestampDataMembers()->prepend(null)
   2 aql:self.getTimeDataMembers()->prepend(null)
   2 aql:self.getTargetName()
   2 aql:self.getTabularSelectableAttributes() - self.additionalMaskFeatures
   2 aql:self.getSuperClasses()
   2 aql:self.getRepresentationTypes()
   2 aql:self.getRelationName()
   2 aql:self.getNumericDataMembers()->prepend(null)
   2 aql:self.getNextOrdinal()
   2 aql:self.getMember().target.getFQName()
   2 aql:self.getMember().reverseCascadeDelete
   2 aql:self.getMember().rangeType
   2 aql:self.getMember().output.target
   2 aql:self.getMember().output <> null
   2 aql:self.getMember().operationType == operation::OperationType::STATIC or self.getMember().operationType == operation::OperationType::INSTANCE
   2 aql:self.getMember().memberType == structure::MemberType::TRANSIENT
   2 aql:self.getMember().memberType == structure::MemberType::STORED
   2 aql:self.getMember().memberType == structure::MemberType::MAPPED and not self.getMember().isReadOnly()
   2 aql:self.getMember().memberType == structure::MemberType::DERIVED
   2 aql:self.getMember().memberType
   2 aql:self.getMember().isQuery
   2 aql:self.getMember().getSimpleDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(namespace::NamedElement).name
   2 aql:self.getMember().getDescription()
   2 aql:self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   2 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).getAllSubClasses()
   2 aql:self.getMember().dataType
   2 aql:self.getDateDataMembers()->prepend(null)
   2 aql:self.getColumn()
   2 aql:self.getAvailableConditionAttributes()
   2 aql:self.getAllInheritedRelationReferences()->select(r | not r.getMember().isQuery)
   2 aql:self.getAllInheritedRelationReferences()->select(f | f.getMember().isQuery)
   2 aql:self.getAllInheritedAttributeReferences()->select(f | f.getMember().isQuery)
   2 aql:self.getAllInheritedAttributeReferences()->select(a | not a.getMember().isQuery)
   1 aql:self.isUpdateAllowed()
   1 aql:self.isTypeAheadField
   1 aql:self.isPerformable()
   1 aql:self.isExportAllowed()
   1 aql:self.isEnabled() and self.getMember().output <> null
   1 aql:self.isEnabled() and self.getMember().memberType == structure::MemberType::STORED
   1 aql:self.isEnabled() and self.getMember().memberType <> structure::MemberType::TRANSIENT and self.getMember().eContainer().isMapped()
   1 aql:self.isEnabled() and self.getMember().memberType <> structure::MemberType::DERIVED
   1 aql:self.isEnabled() and self.getMember().isVisible() and not self.getMember().isQuery
   1 aql:self.isEnabled() and self.getMember().input.rangeType == structure::RangeType::DERIVED
   1 aql:self.isEnabled() and self.getMember().input <> null and self.getMember().input.target.isMapped()
   1 aql:self.isEnabled() and self.getMember().input <> null and not self.getMember().input.target.isMapped())
   1 aql:self.isEnabled() and self.getMember().input <> null
   1 aql:self.isEnabled() and not self.getMember().target.isAbstract() and not self.getMember().oclAsType(structure::OneWayRelationMember).isDerived()
   1 aql:self.isEnabled() and not self.getMember().isQuery
   1 aql:self.isEnabled() and not self.getMember().customImplementation
   1 aql:self.isDeleteAllowed()
   1 aql:self.isCreateAllowed()
   1 aql:self.isButton()
   1 aql:self.isBulk
   1 aql:self.isActiveExpression
   1 aql:self.getUniqueName('package')
   1 aql:self.getUniqueName('function')
   1 aql:self.getUniqueName('fault')
   1 aql:self.getUniqueName('TransferObject')
   1 aql:self.getUniqueName('Operation')
   1 aql:self.getUniqueName('Group')
   1 aql:self.getUniqueName('Enumeration')
   1 aql:self.getUniqueName('Enum')
   1 aql:self.getUniqueName('Entity')
   1 aql:self.getUniqueName('Actor')
   1 aql:self.getTransferObjectViewSelectableAttributes() - self.additionalMaskFeatures
   1 aql:self.getSelectableMenuItemOperations()
   1 aql:self.getSelectableMenuItemOperationTransferObjects()
   1 aql:self.getSelectableMenuItemOperationAccesses()
   1 aql:self.getRoot().eContainer().getAllAttributes()->select(a | a.dataType.oclIsKindOf(type::BooleanType))
   1 aql:self.getRoot().eContainer().getAllAttributes()->prepend(null)
   1 aql:self.getOperationReference().getMember().getDisplayLabel()
   1 aql:self.getOperationReference().getMember()
   1 aql:self.getOperationName()
   1 aql:self.getNamedMetaClasses()->sortedBy(c | c.instanceClassName).instanceClassName->prepend('')
   1 aql:self.getModel().mimeTypes->first()
   1 aql:self.getModel().mimeTypes
   1 aql:self.getModel().advanced and self.getMember().eContainer().oclIsTypeOf(structure::EntityType) and self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   1 aql:self.getModel().advanced and (self.getMember().operationType == operation::OperationType::INSTANCE or self.getMember().operationType == operation::OperationType::STATIC)
   1 aql:self.getMember().staticCreateAccess
   1 aql:self.getMember().output.isUpdateAllowed()
   1 aql:self.getMember().output.isDeleteAllowed()
   1 aql:self.getMember().output <>  null
   1 aql:self.getMember().oclIsTypeOf(structure::TwoWayRelationMember)
   1 aql:self.getMember().oclAsType(structure::OneWayRelationMember).getterExpression
   1 aql:self.getMember().isUpdateAllowed()
   1 aql:self.getMember().isReadOnly()
   1 aql:self.getMember().isExportAllowed()
   1 aql:self.getMember().isDeleteAllowed()
   1 aql:self.getMember().isCreateAllowed()
   1 aql:self.getMember().isComposition() and not self.getMember().isReadOnly()
   1 aql:self.getMember().isComposition()
   1 aql:self.getMember().isAssociation() and self.getMember().isReadOnly()
   1 aql:self.getMember().isAggregation() and self.getMember().isReadOnly()
   1 aql:self.getMember().isAggregation() and not self.getMember().isReadOnly()
   1 aql:self.getMember().isAggregation()
   1 aql:self.getMember().input.wrapAsOptional
   1 aql:self.getMember().input.rangeType
   1 aql:self.getMember().identifier
   1 aql:self.getMember().getDisplayLabel() + ' from ' + self.getMember().eContainer().oclAsType(structure::TransferObjectType).name
   1 aql:self.getMember().getAvaliableStaticCreateAccess()->prepend(null)
   1 aql:self.getMember().eContainer().oclIsTypeOf(structure::TransferObjectType) and self.getMember().operationType == operation::OperationType::MAPPED
   1 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).mapping.target.oclAsType(structure::EntityType).getAllOperations()->select(o | o.isOperationCompatible(self.getMember()))->sortedBy(o | o.name).name->excluding(self.getMember().binding)->prepend(self.getMember().binding)
   1 aql:self.getMember().eContainer().oclAsType(structure::TransferObjectType).isMapped() and self.getMember().output <> null
   1 aql:self.getMember().eContainer().oclAsType(structure::Class).getAllSubClasses()
   1 aql:self.getMember().customImplementation
   1 aql:self.getMember().body
   1 aql:self.getMappableRelations()->includes(element.oclAsType(structure::RelationFeatureReference).getMember())
   1 aql:self.getMappableOperations()->includes(element.oclAsType(operation::OperationReference).getMember())
   1 aql:self.getMappableAttributes()->includes(element.oclAsType(structure::DataFeatureReference).getMember())
   1 aql:self.getLineDisplayLabel()
   1 aql:self.getIdentifierClaim().claimType.toString()
   1 aql:self.getFilterOperationCandidates()
   1 aql:self.getFilter().dataFeature.getMember().getFQName() + ' : ' + self.getFilter().dataFeature.getMember().dataType.name
   1 aql:self.getDiagramElementName(input.context().semanticDecorator()) <> 'InheritedOperation' and self.getDiagramElementName(input.context().semanticDecorator()) <> 'InheritedTransferOperation'
   1 aql:self.getColumn().dataFeature.getMember().getFQName() + ' : ' + self.getColumn().dataFeature.getMember().dataType.name
   1 aql:self.getAvaliableActionContainers()->prepend(null)
   1 aql:self.getAvailableTabularReferenceFieldMembers()
   1 aql:self.getAvailableOperationFormMembers()
   1 aql:self.getAvailableDataFieldMembers()
   1 aql:self.getApplicableAnnotations()->size() > 0
   1 aql:self.getApplicableAnnotations()->first()
   1 aql:self.getApplicableAnnotations()
   1 aql:self.getAnnotationList()
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | o.oclAsType(structure::TransferObjectType).isAccesspoint())
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->select(o | not o.oclAsType(structure::TransferObjectType).isAccesspoint())->union(self.getAllInstancesOf(namespace::Namespace))
   1 aql:self.getAllInstancesOf(structure::TransferObjectType)->asOrderedSet()
   1 aql:self.getAllInstancesOf(namespace::Namespace)->excluding(self)->select(i | self.eAllContents()->excludes(i))->sortedBy(i | i.oclAsType(namespace::NamedElement).getFQName())
   1 aql:self.getAllInheritedRelationReferences()
   1 aql:self.getAllInheritedAttributeReferences()

