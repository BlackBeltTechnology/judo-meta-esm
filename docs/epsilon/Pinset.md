# Pinset (Dataset Extraction)

Pinset is a language that offers specific syntax constructs to extract table-like datasets from models. It facilitates preparing model data for machine learning and data mining by converting it into tabular format.

## Core Purpose

Pinset converts complex model structures into flat tabular data suitable for:
- Machine learning model training
- Data mining and analysis
- Statistical processing
- Export to CSV and other tabular formats

## Basic Dataset Structure

Datasets use rule-based syntax with column generators:

```pinset
dataset <name> over <type> {
    <column generators>
}
```

## Column Generators

### Standard Column

```pinset
column <name> : <expression>
```

Executes EOL expressions to calculate cell values. Supports multi-line blocks:

```pinset
column fullName : self.firstName + " " + self.lastName

column status {
    if (self.isActive) {
        return "Active";
    } else {
        return "Inactive";
    }
}
```

### Properties Accessor

Extracts model attributes with null-safe navigation:

```pinset
properties [attribute1, attribute2 as alias, attribute3]
```

Example:
```pinset
dataset PersonData over Person {
    properties [name, age, email as contactEmail]
}
```

### Reference Accessor

Accesses single-cardinality references:

```pinset
reference <relationshipName>[property1, property2]
```

Example:
```pinset
dataset EmployeeData over Employee {
    properties [name, salary]
    reference department[name as deptName, code as deptCode]
}
```

### Grid Generator

Batch-creates similar columns from parameterized collections:

```pinset
grid {
    keys : <collection>
    header : <nameExpression>
    body : <valueExpression>
}
```

Example:
```pinset
dataset ProductMetrics over Product {
    properties [name]
    
    grid {
        keys : Sequence{"Q1", "Q2", "Q3", "Q4"}
        header : "Sales_" + key
        body : self.getSalesForQuarter(key)
    }
}
```

### Nested Column Generator

Calculates intermediate values usable across multiple columns:

```pinset
from <varName> : <expression> {
    column <nestedCol> : <varName>.<property>
}
```

Example:
```pinset
dataset OrderDetails over Order {
    properties [orderNumber, date]
    
    from customer : self.customer {
        column customerName : customer.name
        column customerEmail : customer.email
        column customerCountry : customer.address.country
    }
}
```

## Filtering Mechanisms

### Guard Clause

Excludes rows failing the condition:

```pinset
dataset ActiveUsers over User {
    guard : self.isActive and self.lastLogin.isDefined()
    
    properties [name, email, lastLogin]
}
```

### From Expression

Specifies exact row elements to process:

```pinset
dataset TopCustomers over Customer {
    from : Customer.all.select(c | c.totalOrders > 100)
                       .sortBy(c | -c.totalSpent)
                       .take(10)
    
    properties [name, totalOrders, totalSpent]
}
```

## Post-Processing Annotations

### Fill Nulls

Replaces null cells:

```pinset
@fillNulls 0
column quantity : self.quantity

@fillNulls "Unknown"
column category : self.category?.name

@fillNulls "mean"
column temperature : self.temperature

@fillNulls "mode"
column status : self.status
```

Supported values:
- Numeric values (0, -1, etc.)
- String values ("Unknown", "N/A", etc.)
- `"mean"` - Replace with column mean
- `"mode"` - Replace with column mode

### Normalize

Scales columns to [0,1] interval:

```pinset
@normalize
column price : self.price

@normalize 100
column percentage : self.score
```

If no max value specified, uses the maximum value in the column.

## Complete Examples

### Basic Dataset

```pinset
dataset PersonDataset over Person {
    properties [name, age, email]
    
    column isAdult : self.age >= 18
    column fullAddress : self.address.street + ", " + self.address.city
}
```

### Dataset with References

```pinset
dataset EmployeeDetails over Employee {
    properties [employeeId, name, hireDate]
    
    reference department[name as deptName]
    reference manager[name as managerName, email as managerEmail]
    
    column tenure : (Native("java.time.LocalDate").now().getYear() - 
                     self.hireDate.getYear())
}
```

### Dataset with Grid

```pinset
dataset MonthlyMetrics over Product {
    properties [productId, name]
    
    grid {
        keys : Sequence{"Jan", "Feb", "Mar", "Apr", "May", "Jun",
                        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"}
        header : "Sales_" + key
        body : self.getMonthlySales(key)
    }
    
    column totalSales : self.sales.sum()
    column averageSales : self.sales.avg()
}
```

### Dataset with Nested Columns

```pinset
dataset OrderAnalysis over Order {
    properties [orderId, orderDate, status]
    
    from customer : self.customer {
        column customerName : customer.name
        column customerSegment : customer.segment
        column customerLifetimeValue : customer.totalSpent
    }
    
    from items : self.items {
        column itemCount : items.size()
        column totalQuantity : items.collect(i | i.quantity).sum()
        column totalValue : items.collect(i | i.price * i.quantity).sum()
    }
}
```

### Dataset with Guards and Annotations

```pinset
dataset CleanedSalesData over SaleRecord {
    guard : self.isValid and self.amount > 0
    
    properties [recordId, saleDate]
    
    @fillNulls "Unknown"
    column region : self.region?.name
    
    @fillNulls 0
    @normalize
    column amount : self.amount
    
    @fillNulls "mode"
    column category : self.product?.category?.name
}
```

### Typeless Dataset

Accepts custom collections beyond model instances:

```pinset
dataset CustomData {
    from : Sequence{
        Tuple{name = "A", value = 1},
        Tuple{name = "B", value = 2},
        Tuple{name = "C", value = 3}
    }
    
    column name : self.name
    column value : self.value
    column squared : self.value * self.value
}
```

### Advanced Aggregation

```pinset
dataset DepartmentSummary over Department {
    properties [name, code]
    
    column employeeCount : self.employees.size()
    column avgSalary : self.employees.collect(e | e.salary).avg()
    column maxSalary : self.employees.collect(e | e.salary).max()
    column minSalary : self.employees.collect(e | e.salary).min()
    column totalBudget : self.employees.collect(e | e.salary).sum()
    
    column seniorCount : self.employees.select(e | e.level = "Senior").size()
    column juniorCount : self.employees.select(e | e.level = "Junior").size()
}
```

## Integration with Picto

Pinset integrates with Picto visualization tool for generating table views:

```pinset
dataset VisualizationData over Model!Element {
    properties [id, name, type]
    
    column childCount : self.children.size()
    column depth : self.getDepth()
}
```

## Operations in Pinset

External operations can be invoked within expressions:

```pinset
dataset EnrichedData over Item {
    properties [id, name]
    
    column category : self.getCategory()
    column score : calculateScore(self)
    column rank : self.computeRank()
}

operation Item getCategory() : String {
    if (self.price > 100) return "Premium";
    if (self.price > 50) return "Standard";
    return "Budget";
}

operation calculateScore(item : Item) : Real {
    return (item.rating * item.salesCount) / 100;
}
```

## Column Dependencies

Previous column values can be referenced in subsequent definitions:

```pinset
dataset DerivedColumns over Product {
    column basePrice : self.price
    column taxAmount : basePrice * 0.2
    column finalPrice : basePrice + taxAmount
    column discount : finalPrice * 0.1
    column salePrice : finalPrice - discount
}
```

## Safe Navigation

Safe navigation operator (`?.`) is supported:

```pinset
dataset SafeData over Order {
    column customerName : self.customer?.name
    column customerCity : self.customer?.address?.city
    column productCategory : self.items.first()?.product?.category?.name
}
```
