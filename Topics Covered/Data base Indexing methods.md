# Database Indexing Methods

## Why Indexes Matter

Without an index, finding a user by email means **scanning every single row** in your table. With 10 million users, that's 10 million rows to check.

With an index on the email column, the database can **jump straight to the right row in milliseconds**.

---

## How Database Indexes Work

### Physical Storage Basics

- Data is stored on disk as a collection of files
- Main table data is typically stored as a **heap file** (rows in no particular order)
- To process data, it must be loaded from disk into memory
- **Without index:** Scan every page one by one (millions of slow disk reads)
- **With index:** Follow a structured path directly to the data you need

### The Cost of Indexes

Indexes aren't free:

| Cost | Description |
|------|-------------|
| **Disk Space** | Additional storage, sometimes nearly as much as original data |
| **Write Performance** | Every insert/update must update all indexes on the table |
| **Memory** | Index structures consume memory |

### When Indexes Might Hurt

- Tables with **frequent writes but infrequent reads** (e.g., logging tables)
- **Small tables** with just a few hundred rows (sequential scan may be faster)

---

## Types of Indexes

### 1. B-Tree Indexes (Most Common)

**Structure:**
- Self-balancing tree with sorted data
- Each node can have **hundreds of children** (not just 2 like binary trees)
- Keys within nodes kept in sorted order
- All leaf nodes at the same depth
- Each node sized to fit a single disk page (~8KB)

**Why B-Trees Are the Default:**
1. Handle both **equality searches** (`email = 'x'`) and **range searches** (`age > 25`)
2. Remain balanced even with random inserts/deletes
3. Minimize disk I/O
4. Self-balancing = predictable performance
5. Maintain sorted order (efficient for ORDER BY)

**Example:**
```sql
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    email VARCHAR(255) UNIQUE
);
```
PostgreSQL automatically creates **two B-tree indexes**: one for primary key, one for unique email.

**When to Use:**
> If you need to decide which index to use in an interview, **B-trees are a safe bet**.

---

### 2. LSM Trees (Log-Structured Merge Trees)

**Best For:** Write-heavy workloads (e.g., metrics ingestion, logging)

**How They Work:**
- Writes go to an in-memory buffer first
- Buffer periodically flushed to disk as immutable sorted files
- Background compaction merges files

**Trade-offs:**
- ✅ Much faster writes than B-trees
- ❌ Reads can be slower (may need to check multiple files)
- ❌ Background compaction uses resources

**Used By:** Cassandra, RocksDB, LevelDB

---

### 3. Hash Indexes

**Best For:** Exact match lookups only

**How They Work:**
- Hash function maps key to bucket location
- O(1) lookup time for exact matches

**Trade-offs:**
- ✅ Extremely fast for exact lookups
- ❌ **Cannot do range queries** (`age > 25`)
- ❌ Less common in practice

---

### 4. Geospatial Indexes

**Best For:** Location-based queries

**Common Types:**
- **R-Trees:** Index bounding rectangles
- **Quadtrees:** Recursively divide 2D space
- **PostGIS:** PostgreSQL extension for geospatial

**Example Use Cases:**
- "Find restaurants within 5 miles"
- "Find all users in this region"

---

### 5. Inverted Indexes (Full-Text Search)

**Best For:** Searching text content

**How They Work:**
- Map words/terms → list of documents containing them
- "The" → [doc1, doc5, doc23]
- "quick" → [doc3, doc5, doc89]

**Used By:** Elasticsearch, PostgreSQL full-text search

**Example Use Cases:**
- Search tweets containing specific words
- Document search

---

## Index Optimization Patterns

### Composite (Compound) Indexes

Index on **multiple columns** for queries that filter on multiple fields.

```sql
CREATE INDEX idx_city_date ON events(city, date);
```

**For query:** "Find events in San Francisco on December 25th"

**Column Order Matters:** Index on `(city, date)` can satisfy:
- Queries on `city` alone ✅
- Queries on `city AND date` ✅
- Queries on `date` alone ❌ (need to scan all cities first)

---

### Covering Indexes

Include **all columns needed by query** in the index itself.

```sql
CREATE INDEX idx_user_email_name ON users(email, name);
```

For query `SELECT name FROM users WHERE email = 'x'`:
- Database can return `name` directly from index
- Never needs to access the main table
- Called an "**index-only scan**"

---

## External Index Systems

For specialized needs beyond what your primary database supports:

| System | Use Case | Notes |
|--------|----------|-------|
| **Elasticsearch** | Full-text search | Search tweets, documents |
| **PostGIS** | Geospatial queries | PostgreSQL extension |

**Sync Pattern:** Primary database → CDC (Change Data Capture) → Search index

**Trade-off:** Search index will lag slightly behind primary database (eventual consistency), but this is usually acceptable for search use cases.

---

## Interview Strategy

### Think About Query Patterns

1. **What fields are you querying frequently?** → Add indexes
2. **Looking up users by email?** → Index the email column
3. **Fetching a user's orders?** → Index user_id on orders table
4. **Complex query on multiple fields?** → Consider composite index

### Quick Decision Guide

| Query Type | Index Type |
|------------|------------|
| Exact match + Range queries | B-Tree |
| Write-heavy workload | LSM Tree |
| Exact match only | Hash (rare) |
| Location queries | Geospatial (R-Tree, PostGIS) |
| Text search | Inverted Index (Elasticsearch) |

---

## Key Takeaways

1. **B-trees are the default** - use them unless you have a specific reason not to
2. **Indexes speed up reads but slow down writes**
3. **Don't over-index** - only index columns you query frequently
4. **Column order matters** in composite indexes
5. **Use external systems** (Elasticsearch, PostGIS) for specialized search needs
6. For **infrastructure interviews**, know the trade-offs in depth
7. For **full-stack interviews**, basic understanding of when/why to use indexes is sufficient
