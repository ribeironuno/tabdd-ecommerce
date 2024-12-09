<h1> TABDD ECOMMERCE 24/25</h1>

> [!NOTE]
> - 1230201 - Nuno Ribeiro 
> - 1230211 - Rui Neto
> - 1230212 - Simão Santos

<h2>Table of Contents</h2>

- [1. Domain Model](#1-domain-model)
  - [1.1. SQL - Oracle DB](#11-sql---oracle-db)
  - [1.2. NoSQL - MongoDB](#12-nosql---mongodb)
    - [1.2.1. Patterns Used](#121-patterns-used)
- [2. Architecture](#2-architecture)
- [3. User Stories](#3-user-stories)
- [4. Indexes and Optimizations Used](#4-indexes-and-optimizations-used)
  - [4.1. Data generation](#41-data-generation)
  - [4.2. MongoDB](#42-mongodb)
    - [4.2.1. Search products by category](#421-search-products-by-category)
    - [4.2.2. Search for all reviews of a specific item](#422-search-for-all-reviews-of-a-specific-item)
  - [4.3. Oracle](#43-oracle)
    - [4.3.1. Get the orders of a specific customer](#431-get-the-orders-of-a-specific-customer)


## 1. Domain Model

The following image shows our domain model. Red classes represent the entities stored in Oracle and the green classes the entities stored in MongoDB.

| ![](/images/domain_model.png) |
| :---------------------------: |
|        _Domain Model_         |

### 1.1. SQL - Oracle DB

SQL databases are relational, ensuring **ACID compliance** for transactions. They are ideal for structured data with
well-defined relationships, where **consistency** and **integrity** are critical. With this in mind, we decided to keep the following classes in SQL as the schema presents:

![](./images/sql_schema.png)

The provided schema is highly relational, with multiple tables such as `CUSTOMERS`, `ORDERS`, `ORDER_ITEMS`, `ORDER_LOGS`, and `VOUCHERS` connected through well-defined relationships. SQL databases are the ideal choice for the following reasons:

1. **Relational Data**: The schema relies on strong relationships between entities (e.g., `CUSTOMERS`, `ORDERS` and `VOUCHERS` or `ORDERS`, `ORDER_ITEMS` and `ORDER_LOGS`), which are best managed using foreign keys to enforce referential integrity.

2. **Transactional Integrity**: Operations such as order creation or voucher redemption often involve updating multiple tables simultaneously, requiring atomic transactions to maintain consistency. For example, the `WAREHOUSE_PRODUCT_STOCK` table tracks the stock levels for each product, which is critical to ensure data accuracy and integrity. By using SQL, we can leverage its robust transaction handling to prevent issues like over-selling or stock mismatches, ensuring reliable and consistent inventory management.

3. **Structured Data and Constraints**: The schema includes strictly defined fields (`varchar`, `date`, `float`, etc.), with constraints like primary keys, foreign keys, and not-null validations. These rules are critical for maintaining data integrity and are natively enforced in SQL.

4. **Data Consistency**: SQL's strict schema ensures consistency across all tables, reducing the risk of invalid or incomplete data. MongoDB's flexible schema could lead to inconsistencies if not carefully managed.

Given the relational nature, need for transactions, and structured data requirements, SQL databases are a better fit for this part of the data.

### 1.2. NoSQL - MongoDB

NoSQL databases are highly scalable and schema-less, making them suitable for **unstructured** or **semi-structured data**, **fast reads/writes**, and handling **diverse query patterns**.

| Entity                              | Description                                                                                                                                                                                                               |
| ----------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Analytics**                       | Involves collecting large volumes of data (site visits, help button clicks) that are often queried in aggregate. NoSQL is better suited for this due to its scalability and ability to handle large datasets efficiently. |
| **HelpButtonClick**                 | Captures transient and rapidly growing data. NoSQL supports high write throughput and flexible schemas for event logging.                                                                                                 |
| **SiteVisit**                       | Involves tracking large amounts of session data, requiring high availability and scalability over strict consistency.                                                                                                     |
| **ShoppingCart**                    | Shopping cart data is often short-lived, updated frequently, and specific to a session. NoSQL allows faster read/write operations and is less concerned with enforcing relational constraints.                            |
| **Item**                            | Items have diverse attributes (description, suppliersList, priceHistory) that vary widely. NoSQL's schema flexibility accommodates this variability better than SQL.                                                      |
| **Warehouse**                       | Warehouse data is operational and doesn't require the relational consistency of SQL. It benefits from NoSQL's partitioning capabilities for scalability.                                                                  |
| **Review**                          | Reviews are unstructured, user-generated content. NoSQL is better for storing this type of data due to its flexible schema and scalability.                                                                               |
| **GeneralCategory and Subcategory** | These entities define a hierarchy of categories and products, which can be represented effectively in NoSQL's flexible document structure.                                                                                |
| **PriceHistory**                    | Price changes over time are time-series data. NoSQL is well-suited for time-series workloads due to its scalability and fast writes.                                                                                      |

#### 1.2.1. Patterns Used

To efficiently structure the MongoDB collections and optimize performance, scalability, and flexibility, several established design patterns were utilized. These patterns address specific challenges related to data size, query efficiency, and schema evolution:

**Schema Versioning**

Schema versioning is applied in all collections.  
This pattern was used because in the future we may have different schemas for the same document, either due to the evolution of our data model or the integration of external data. By adding a `schemaVersion` field to each document, we can ensure compatibility between older and newer data formats.

**Subset Pattern**  
The subset pattern is used in the **Reviews** collection.  
In our e-commerce system, a product may have a long list of reviews. Instead of storing all reviews directly within the product document, only the most recent `10` reviews are embedded, and the rest are stored in a separate collection. This approach reduces the size of the working set when querying a product, improving read performance.

**Computed Pattern**  
The computed pattern is used for **Ratings** and when a user adds items to the shopping cart.

- To optimize the average rating calculation, we introduced two fields for each item: `totalRating` and `numReviews`. With this approach, whenever a new review is submitted, we simply update these fields by adding the new values, eliminating the need to recalculate the average from scratch each time. This makes the process significantly faster and more efficient.
- When a user adds an item to their shopping cart, the computed `total` price is stored alongside the cart data. This ensures that the total is readily available for quick retrieval without recalculating it for every query.

**Aggregated Model**  
The aggregated model is also applied to the **Shopping Cart**, as it contains the list of products.  
This design embeds product data directly within the cart document. By storing related data together, the aggregated model reduces the need for joins or separate queries.

**Tree Pattern**  
The tree pattern is used in the **ancestorCategories** field of the items.  
This pattern is employed to represent hierarchical relationships between entities, such as general categories and subcategories. The tree pattern allows efficient traversal of hierarchical data.

## 2. Architecture

The system architecture consists of three backend components: `Analytics`, `Items`, and `OrdersAndUsers`. The `Analytics` and `Items` components each have their own dedicated database, following a database-per-service design pattern. In contrast, the `OrdersAndUsers` component shares a database with the `Items` component to manage a many-to-one relationship. Each backend component provides a REST API, enabling interaction with the frontend. The following image illustrates the system architecture:

![](./images/architecture.png)

## 3. User Stories

<h3> &#x1F53D; US1: As an unregistered user, I want to register in the system. </h3>

The following query handles the creation of a customer.

```SQL
INSERT INTO customers (ID, ACCOUNT_ID, VAT_NUMBER, NAME, CODE, EMAIL, PASSWORD, ACCEPTANCE_DATE, LOYALTY_POINTS, COUNTRY, CITY, STREET, POSTAL_CODE)
VALUES (CUSTOMERS_SEQ.NEXTVAL, :account_id, :vat_number, :name, :code, :email, :password, :acceptance_date, :loyalty_points, :country, :city, :street, :postal_code)
```
The interface for creating a user is presented below: 

![](./images/us1.png)

<h3> &#x1F53D; US2: As a system user, I want to view all the information about a particular product. </h3>

This user story focuses on providing users with a detailed view of a specific item. To achieve this, a dedicated page to list all the products and services (separately) was created. This view includes **pagination** to avoid large amounts of data transfers. Also, in the products page, the user can search by category, which under the hood uses the **index** talked about in the indexes application section.

The list interface is shown below:

![](./images/list_products.png)

Then, when a user clicks an item, the backend retrieves the requested details using the following MongoDB query, which filters by the item's unique identifier:

```java
"{ '_id': "[itemId]" }"
```

The interfaces for products details is shown below:

![](./images/product_details.png)

The interfaces for services details is shown below:

![](./images/service_details.png)

<h3> &#x1F53D; US3: As Customer, I want to buy items. </h3>

This user story is more complex as it requires integration between two services: the product service and the orders service.

The shopping cart data is stored in MongoDB, leveraging the **Aggregation Model** with embedded content to preserve a complete history of all information.

The **checkout process** involves communication with Revolut as the payment provider. Upon checkout initiation, a booking is created. If the user fails to complete the payment within five minutes, a background job automatically cancels the outdated checkout, allowing the user to retry.

To prevent excessive orders, the backend enforces a restriction: shopping carts with a total value exceeding €2,000 are blocked. This check is performed every time a product is added to the cart.

The provided images illustrate the shopping cart summary, checkout process, and order confirmation. Additional features include applying vouchers and completing payments in a new tab.

![Shopping Cart](./images/us3_1.png)

![Checkout Process](./images/us3_2.png)

![Order Confirmation](./images/us3_3.png)

<h4> Document Collection </h4>

A collection of the shopping cart document is represented below. It's complying with the aggregate model. This type of collection is possible thanks to MongoDB. 


```json
{
  "_id": "6752715c46ac88175704a40e",
  "customerId": "2e5a88da-9051-4ea0-91a8-d642b367ce9e",
  "shoppingCartItems": [
    {
      "_id": "e06ebe03-8c2a-49c6-b3fc-1a9c00b7bd04",
      "name": "Smartphone X",
      "type": "product",
      "purchasePrice": "450",
      "quantity": 4
    }
  ],
  "checkout": {
    "externalOrderId": "67535bc4-9d38-a120-8f9f-7a0f2f6d9fa2",
    "internalOrderId": "6752715c46ac88175704a40e",
    "checkoutUrl": "https://sandbox-checkout.revolut.com/payment-link/02c2ff7b-9b34-40d6-bf55-83cd1d51b568",
    "expiresAt":  "1733516528980",
    "createdTime": "1733516228980"
  },
  "shippingCost": "0",
  "total": "450",
  "discount": "0",
  "deliveryAddress": {
    "country": "USA",
    "city": "City",
    "street": "Street",
    "postalCode": "4800"
  },
}
```

<h4> Stock Retention Logic </h4>

The stock management logic is implemented in SQL using two columns: liveStock and realStock.

- liveStock decreases when a user clicks “Proceed to Checkout,” reserving the item for that user.
- If the user fails to complete the purchase within five minutes, the system restores the reserved stock back to liveStock.
- If the purchase is successful, realStock is decreased permanently, leaving liveStock as it is.

This ensures consistent stock rotation, as shown below.

![alt text](./images/us3_4.png)

<h3> &#x1F53D; US4: As Customer, I want to know the ratings/comments of the products I intend to buy. </h3>

This user story aims to provide customers with insight associated with products and services through ratings and comments. To implement this feature efficiently, the MongoDB **subset** pattern was utilized.

Each product or service document maintains a subset of the most recent `10` reviews. This ensures quick access to the most relevant feedback without requiring an extensive query.

For customers who wish to view more than the initial 10 reviews, a "Show More" button is available. This triggers an additional query to the reviews collection, filtered by the item's unique ID, which is indexed for optimized retrieval. The MongoDB query looks like this:

```java
"{ 'item_id': ?0 }"
```

Storing the last 10 reviews in the product/service document reduces the number of database calls for typical interactions, as most users primarily view recent reviews.

Just the 10 most recent reviews:

![alt text](./images/reviews_01.png)

All the reviews:

![alt text](./images/reviews_02.png)

<h3> &#x1F53D; US5: As Customer, I want to track the current status of a specific purchase. </h3>

For this user story the following query was created. This query retrieves the orders of a customer.

```SQL
SELECT PUBLIC_ID, CREATED_AT, SHIPPING_CODE, TOTAL, STATUS 
FROM ORDERS o
WHERE o.CUSTOMER_ID = :customer_id
ORDER BY o.CREATED_AT DESC
OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
```
The following image displays the user interface for this user story.

![](./images/us5.png)

<h3> &#x1F53D; US6: As Warehouse Manager, I want to know which are the suppliers of the best-selling items. / US7: As Warehouse Manager, I want to know which suppliers provide the best-selling items. </h3>

The implementation involves querying both services and products collections to identify the top 5 best-selling items.

A MongoDB aggregation pipeline is used to sort items by their `purchaseCounter` in descending order and limit the results to the top 5 from each collection. The query for this operation is as follows:

```java
pipeline = {
    "{ '$sort': { 'purchaseCounter': -1 } }",
    "{ '$project': { " +
        "'_id': 1, " +
        "'name': 1, " +
        "'purchaseCounter': 1, " +
        "'suppliers': 1 " +
    "} }",
    "{ '$limit': 5 }"
}
```

The results from the products and services collections are combined, sorted again by `purchaseCounter`, and the top 5 items are selected. This ensures a unified list of the best-selling items across both item types.

Finally, the frontend displays:

- Item Name.
- List of Suppliers for easy access to sourcing information.
- Purchase Counter (indicating popularity).

![](./images/warehouse_best_selling.png)

<h3> &#x1F53D; US8: As Warehouse Manager, I want to know the most-voted items and their suppliers. </h3>

This user story focuses on providing the Warehouse Manager with visibility into the items that have received the highest number of reviews (votes), along with their respective suppliers. 

A MongoDB aggregation pipeline is used to sort items by their `numReviews` field in descending order, ensuring the most-voted items are prioritized. The query for this operation is as follows:

```java
pipeline = {
    "{ '$sort': { 'numReviews': -1 } }",
    "{ '$project': { " +
        "'_id': 1, " +
        "'name': 1, " +
        "'numReviews': 1, " +
        "'suppliers': 1 " +
    "} }",
    "{ '$limit': 5 }"
}
```

Results from the products and services collections are merged, sorted again by `numReviews`, and the top 5 items overall are selected. This ensures that the data represents the most-voted items across both item types.

The Warehouse Manager interface displays:

- Item Name
- Number of Reviews (indicating customer engagement)
- List of Suppliers for sourcing and inventory management

![](./images/warehouse_most_voted.png)

<h3> &#x1F53D; US9: As Warehouse Manager, I want information about products that have reached their minimum stock level, and which suppliers supply these items. </h3>

This user story revolves around stock management, which is implemented in an SQL table to leverage **ACID properties**. This ensures safety and consistency, particularly for sequential operations, preventing issues with concurrent requests.

The query below retrieves products from the SQL database, where additional data from MongoDB is combined to produce the final output:

```sql
SELECT 
    wps.product_id, wps.warehouse_code, wps.live_stock, wps.stock, wps.min_stock
FROM WarehouseProductStock wps
WHERE wps.live_stock < wps.min_stock
```

For visualization, the Warehouse Manager can view the following interface:

![alt text](./images/us9.png)

<h3> &#x1F53D; US11: As Delivery Order Manager, I want the system to provide the location of orders on a specific day and time. / US12: As Delivery Order Manager, I want to know the route taken by a particular order. </h3>

```SQL
SELECT 
    o.PUBLIC_ID AS O_PUBLIC_ID,
    o.CREATED_AT AS O_CREATED_AT, 
    O.SHIPPING_CODE AS O_SHIPPING_CODE,
    o.VOUCHER_ID AS O_VOUCHER_ID,
    o.TOTAL AS O_TOTAL,
    o.DISCOUNT AS O_DISCOUNT,
    o.SHIPPING_FEE AS O_SHIPPING_FEE,
    o.STATUS AS O_STATUS,
    o.COUNTRY AS AD_COUNTRY,
    o.CITY AS AD_CITY,
    o.STREET AS AD_STREET,
    o.POSTAL_CODE AS AD_POSTAL_CODE,
    oi.ITEM_ID AS OI_ITEM_ID,
    oi.NAME AS OI_NAME,
    oi.QUANTITY AS OI_QUANTITY,
    oi.UNIT_SALE_PRICE AS OI_UNIT_SALE_PRICE,
    ol.ID AS OL_ID,
    ol.AUTHOR AS OL_AUTHOR,
    ol.ORDER_STATUS AS OL_ORDER_STATUS,
    ol.CREATED_AT AS OL_CREATED_AT,
    ol.NOTES AS OL_NOTES,
    ol.COUNTRY AS OLAD_COUNTRY,
    ol.CITY AS OLAD_CITY,
    ol.STREET AS OLAD_STREET,
    ol.POSTAL_CODE AS OLAD_POSTAL_CODE
FROM ORDERS o
INNER JOIN ORDER_LOGS ol ON o.ID = ol.ORDER_ID
INNER JOIN ORDER_ITEMS oi ON o.ID = oi.ORDER_ID
WHERE o.PUBLIC_ID = :public_id
```

As the user interface displays, the delivery order manager can view the location of orders trough the order log history.

![](images/us11_and_12.png)

<h3> &#x1F53D; US13: As Manager, I want to know all the products purchased by the customer who used the highest number of vouchers purchased. </h3>

The implementation of this user story is strategically designed in two distinct phases to efficiently handle the requirement of identifying the top voucher-using customer and retrieving their product purchase history:

- The first query identifies the customer who has used the most vouchers by:

```sql
    SELECT CUSTOMER_ID AS id, C2.NAME, COUNT(VOUCHER_ID) AS voucher_count
    FROM ORDERS
    JOIN CUSTOMERS C2 ON ORDERS.CUSTOMER_ID = C2.ID
    WHERE VOUCHER_ID IS NOT NULL
    GROUP BY CUSTOMER_ID, C2.NAME
    ORDER BY COUNT(VOUCHER_ID) DESC
    FETCH FIRST 1 ROWS ONLY
```

- The second query retrieves the selected customer's product purchase history with pagination:
```sql
    SELECT ot.ITEM_ID        AS item_id,
           ot.NAME           AS item_name,
           COUNT(ot.ITEM_ID) AS item_count
    FROM ORDERS o
             JOIN ORDER_ITEMS ot ON o.ID = ot.ORDER_ID
    WHERE o.CUSTOMER_ID = :customer_id
    GROUP BY ot.ITEM_ID, ot.NAME
    ORDER BY item_count DESC
    OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
```

This two-query strategy is crucial because:
- The top voucher user might have change over time, and for that reason we need to separate the queries. Otherwise, the manager could see the first page of User X and after clicking on next it could lead to User Y.
- Pagination is essential for managing large datasets
- Separating user identification from product retrieval allows for more flexible and performant querying

<h4> Visualization </h4>

The manager interface displays:
- User information of the top voucher user
- Product purchase summary including:
  - Global product ID
  - Product name
  - Total quantity purchased

An interactive "View Product" action enables detailed product exploration by navigating to a comprehensive product detail page.

![alt text](./images/us_13.png)


<h3> &#x1F53D; US14: As Manager, I want to know which purchases were made between June and August 17, with a preparation time of less than 10 hours and a delivery date more than 10 days after the purchase date. </h3>

The query below is dynamically generated on the backend based on the filters applied on the frontend.

```SQL
SELECT PUBLIC_ID, CREATED_AT, SHIPPING_CODE, TOTAL, STATUS, ACCOUNT_ID, PREPARATION_TIME_H, DELIVERY_TIME_H
FROM ORDERS o
INNER JOIN CUSTOMERS c ON c.ID = o.CUSTOMER_ID
WHERE o.CREATED_AT >= :purchase_start_date AND o.CREATED_AT <= :purchase_end_date
AND o.preparation_time_h < 100
AND o.delivery_time_h < 400
ORDER BY o.CREATED_AT DESC
OFFSET :offset ROWS FETCH NEXT :limit ROWS ONLY
```

The **preparation time** and **delivery time** values are computed and stored whenever the respective order log is inserted into the system. This precomputation ensures that these values do not need to be recalculated each time the query is executed, thereby improving query performance.

The following image shows the user interface for the current user story:

![](./images/us14.png)

<h3> &#x1F53D; US15: As Manager, I want information about the monthly purchases volume for products stored in warehouses where stock is at least 50% above the minimum, for the year 2018. </h3>

This user story focuses on providing insights into monthly purchase trends for well-stocked items during 2018.

The following query retrieves the required data by:

- Filtering products stored in warehouses where `live_stock` is at least 50% above the minimum stock level.
- Restricting results to orders placed in the year 2018.
- Aggregating the total quantity purchased per month for each product.

```SQL
SELECT 
    EXTRACT(MONTH FROM o.CREATED_AT) AS purchase_month,
    oi.ITEM_ID AS product_id,
    oi.NAME AS product_name,
    SUM(oi.QUANTITY) AS total_quantity
FROM ORDERS o
JOIN ORDER_ITEMS oi ON o.ID = oi.ORDER_ID
JOIN WAREHOUSE_PRODUCT_STOCK wps ON oi.ITEM_ID = wps.PRODUCT_ID
WHERE wps.live_stock >= wps.min_stock * 1.5
  AND EXTRACT(YEAR FROM o.CREATED_AT) = 2018 
GROUP BY EXTRACT(MONTH FROM o.CREATED_AT), oi.ITEM_ID, oi.NAME
ORDER BY purchase_month, total_quantity DESC
```

The Manager interface displays a breakdown of last 6 months purchases by product:

![](./images/purchase_volume_2018.png)

<h3> &#x1F53D; US16: AS CIO, I want the system to keep track of product stock in real-time to provide accurate product availability information to customers. </h3>

This user story assumes that "real-time" updates occur whenever the CIO refreshes the page. Each refresh prompts the frontend to request updated product information from the backend. 

The query retrieves stock details, including warehouse and product information, which is then displayed on the frontend:

```sql
SELECT new WarehouseProductStock(
    wps.productId, wps.warehouseCode, wps.liveStock, wps.stock, wps.minStock
)
FROM WarehouseProductStock wps
````

<h4> Visualization </h4>

The frontend displays the data grouped by product, with detailed warehouse information nested under each product.

![alt text](./images/us16.png)

<h3> &#x1F53D; US17: As CIO, I want to know the monthly sales trends for the 5 best-selling products over the past 6 months. </h3>

This user story requires sub-queries to retrieve and organize data in multiple steps, focusing on recent sales, top products, and the final output.

- The `recent_orders` sub-query retrieves orders from the past 6 months, ensuring null values in `oi.quantity` are handled with `COALESCE`. The calculation for the 6-month range is based on `o.created_at` and with the `ADD_MONTHS` native method.

- The `top_products` sub-query calculates the total quantity sold for each product and limits the results to the top 5 products using `FETCH FIRST 5 ROWS ONLY`.

- The final query combines these sub-queries, joining them on `item_id` and ordering the results by `sale_month` and `product_name` to display the necessary information.

```sql
WITH recent_orders AS (
    SELECT 
        oi.item_id,
        oi.name AS product_name,
        TO_CHAR(o.created_at, 'YYYY-MM') AS sale_month,
        SUM(COALESCE(oi.quantity, 0)) AS total_quantity_sold,
        SUM(COALESCE(oi.quantity, 0) * oi.unit_sale_price) AS total_sales
    FROM orders o
    JOIN order_items oi ON o.id = oi.order_id
    WHERE o.created_at >= ADD_MONTHS(TRUNC(SYSDATE, 'MM'), -6) -- Past 6 months
    GROUP BY oi.item_id, oi.name, TO_CHAR(o.created_at, 'YYYY-MM')
),
top_products AS (
    SELECT 
        item_id,
        product_name,
        SUM(total_quantity_sold) AS overall_quantity_sold
    FROM recent_orders
    GROUP BY item_id, product_name
    ORDER BY overall_quantity_sold DESC
    FETCH FIRST 5 ROWS ONLY -- Top 5 products
)
SELECT 
    rp.sale_month,
    tp.product_name,
    rp.total_quantity_sold,
    rp.total_sales
FROM recent_orders rp
JOIN top_products tp ON rp.item_id = tp.item_id
ORDER BY rp.sale_month, tp.product_name
```

<h4> Visualization </h4>

On the frontend, it is possible to view a list of products and information on monthly sales.

![alt text](./images/us17.png)

<h3> &#x1F53D;  US18: As CIO, I want to know the number of site visits per day and week during the current year. </h3>

To fulfill this user story, an endpoint was implemented that listens to frontend requests and records each site visit in a MongoDB collection, every time the user enters a new page.

The backend processes the data and stores it in MongoDB. MongoDB was chosen due to its capacity of scaling due to the distributed aspect of it where it is very suitable considering that this is an e-commerce application where users can access the application from all over the world. Also, there is the **fault tolerance** aspect that Mongo brings with the distributed aspect. A disadvantage could be the concurrency and some data could be lost, but taking into consideration this is not a sensitive information.

<h4> Document Collection </h4>

Below is an example of the shopping cart document. The use of MongoDB's aggregation capabilities ensures all related data is embedded within a single collection:

```json
{
  "_id": "674149797176e06850b4f7ef",
  "date": "2024-11-09T05:37:46.893Z",
  "page": "product/tablet/138",
  "location": {
    "type": "point",
    "coordinates": [
      84.04455722688812,
      39.6523869380743
    ]
  }
}
```

The logic to respond to the user story is inspire on the computed logic pattern, where we will be calculating over the time the new daily and weekly visits, each day. Doing this we introduce a controlled redundancy in order to facilitate the retrieve process afterwards. The logic is to avoid overloading the database by constantly grouping visits, and so in a more practical way, there is an automatic action that is triggered every day at 00:00 and its function is to calculate the day's visits and update the document that covers every day and every week.

The design aligns with the `Aggregation Model pattern`, enabling all necessary data to be fetched in a single request. This approach satisfies the user story requirement to provide daily and weekly metrics for the entire year. Below is an example of the aggregated document:

```json
{
  "_id": 2023,
  "todayVisits": 550,
  "totalYearVisits": 198063,
  "dayDates": [
    {
      "date": "2023-01-01T00:00:00.000Z",
      "dayNumber": 1,
      "visits": 718
    },
    {...}
  ],
  "weeklyVisits": [
    {
      "startDate": "2023-01-01T00:00:00.000Z",
      "endDate": "2023-01-07T00:00:00.000Z",
      "weekNumber": 1,
      "visits": 3707
    },
    {...}
  ]
}
```

<h4> MongoDB Document Size Validation </h4> 

To ensure the document remains under MongoDB’s 16MB size limit, a test script was created to generate and validate the document size. The results confirm the approach is viable by an aggregation call to see the size of document, where it was detected that will all the days filled the size is 0.9MB.

```
// Query
db[“year-visit-metrics”].aggregate([
  {
    “$project": {
      “size_bytes": { ‘$bsonSize’: ‘$$ROOT’ },
      “size_KB": { ‘$divide’: [{ ‘$bsonSize’: ‘$$ROOT’}, 1000] },
      “size_MB“: { ‘$divide’: [{”$bsonSize": ‘$$ROOT’}, 1000000] }
    }
  }
])

// Result:
{
  _id: 2024,
  size_bytes: 912601,
  size_KB: 912.601,
  size_MB: 0.912601
}
```

This approach balances network efficiency with computational load, prioritizing a pre-aggregated format for easy retrieval over lower throughput.

<h4> Visualization </h4>

On the frontend, the CIO can toggle between daily and weekly views to display visit metrics. The backend response is pre-aggregated, allowing the frontend to render the data immediately without additional processing. The following visualizations showcase the daily and weekly metrics:
• Daily View: Displays visits per day.
• Weekly View: Summarizes visits for each week.

![alt text](./images/us18_1.png)

![alt text](./images/us18_2.png)

<h3> &#x1F53D; US19: As CIO, I want to know, the geographic location of visitors and the most popular pages on the site. </h3>

For this user story, we utilized the collection responsible for logging site visits. Since the data involves geographic locations, we implemented a **Geospatial Index**, which is optimized for handling location-based queries and significantly enhances query performance. Below is the required structure for storing data in the collection:

```json
{
  "_id": "674149797176e06850b4f7ef",
  "date": "2024-11-09T05:37:46.893Z",
  "page": "product/tablet/138",
  "location": {
    "type": "point",
    "coordinates": [
      84.04455722688812,
      39.6523869380743
    ]
  }
}
```

For the creation of the a **Geospatial Index** the code is the following:

```
db["site-visit-collection"].createIndex({ location: "2d" })
```

<h4> Aggregation query </h4> 

With the index created, it is quicker to aggregate the information and present it to the frontend with the. Below it is possible to verify the aggregation that it groups by the locations and it projects only the necessary information.

```
db["site-visit-collection"].aggregate([
    {
        $group: {
            _id: '$location.coordinates',
            visitCount: { $sum: 1 }
        }
    },
    {
        $project: {
            location: '$_id',
            visitCount: 1,
            _id: 0
        }
    }
])
```

<h4> Visualization </h4> 

On the frontend the CIO can verify the location affluence by a bubble chart.

![alt text](./images/us19.png)

<h3> &#x1F53D; US20: As CIO, I want to know which pages have the highest user abandonment rates and which pages have the most users clicking the help button. </h3>

Following the logic of the previous user stories about recording user actions, here a help button has been created on the frontend that can be consulted by the user. It is also has the request to register the event of abandonment.

The requests received from the frontend it says what are the action of the user, like the following payload:

```json
{
    "page": "product/keyboard-123",
    "action": "HELP_BUTTON_CLICK"
}
```

<h4> Collection Document </h4>

These requests are all stored in a collection in which the _id is the name of the page, so they have an index for faster retrieval. The **computed pattern** is also used, in the sense that each request increases the number of times the user performs an action.

```json
{
  "_id": "product/tablet/138",
  "helpButtonClicks": 57,
  "userAbandonment": 44,
  "totalVisits": 1891,
}
```

<h4> Visualization and query </h4>

The query is straightforward: it uses pagination, allowing the CIO to specify the attribute they want to sort by like pages with the highest number of tabs opened, visits, or help buttons loaded. Pagination is implemented to optimize the search process by avoiding sending all data at once. Additionally, the CIO can switch between different years, as demonstrated in the image below.

![alt text](./images/us20.png)

## 4. Indexes and Optimizations Used

### 4.1. Data generation


To evaluate index performance effectively, a substantial amount of data is 
required. To meet this need, we developed a suite of scripts designed to 
generate domain-specific data. The following snippet demonstrates how data 
generation parameters can be configured. These scripts produce five JSON files: 
`customers.json`, `orders.json`, `products.json`, `services.json`, and 
`warehouses.json`. Once generated, the data is subsequently inserted into the 
respective database.

```py
# GLOBAL
DATE_LOWER_BOUND = datetime(2024, 1, 1)
DATE_UPPER_BOUND = datetime(2024, 11, 30)

# CUSTOMERS
CUSTOMERS_TO_GEN = 3000

# WAREHOUSES
WAREHOUSES_TO_GEN = 10
WAREHOUSE_CAPACITY_LB = 5000
WAREHOUSE_CAPACITY_UB = 10000

# items
NUM_SUPPLIERS_LB = 1
NUM_SUPPLIERS_UB = 5
NUM_REVIEWS_LB = 1
NUM_REVIEWS_UB = 20
PRICE_LB = 10
PRICE_UB = 200
NUM_PRICE_ENTRIES_LB = 1
NUM_PRICE_ENTRIES_UB = 5
PURCHASE_PRICE_LB = 50
PURCHASE_PRICE_UB = 70

# PRODUCTS
PRODUCTS_TO_GEN = 2000

# SERVICES
SERVICES_TO_GEN = 400

# ORDERS
ORDERS_TO_GEN = 40000
```

### 4.2. MongoDB

#### 4.2.1. Search products by category

The initial query to fetch products by category was slower due to the lack of an index on the `ancestorCategories` field. MongoDB performed a full collection scan, which increased execution time. So, an index was added to the `ancestorCategories` to improve query efficiency. The index ensures that MongoDB can quickly locate documents where the specified category or its ancestors match the query criteria.

The index is added as follows:

```
db.products.createIndex({ ancestorCategories: 1 })
```

Then, the query is done as follows:

```
"{ 'ancestorCategories': "[itemId]" }"
```

The following image presents the execution plan **without** index optimization. The query performs a full table scan, which is inefficient for large datasets.

![alt text](./images/search_product_by_category_index_01.png)

The following image presents the execution plan **with** the index for optimization. 

![alt text](./images/search_product_by_category_index_02.png)

Before optimization, the query executed in 68 ms. After adding the index, execution time dropped to 9 ms, representing an 86.7% performance improvement.

| Metric         | Without Index | With Index | Improvement |
| -------------- | ------------- | ---------- | ----------- |
| Execution Time | 68 ms         | 9 ms       | 86.7%       |

- Without Index: MongoDB performed a `COLLSCAN` (collection scan), iterating through all documents to find matching results. This is inefficient for large collections.
- With Index: The query used an `IXSCAN` (index scan), directly accessing relevant documents based on the indexed field, greatly reducing the number of documents scanned.

#### 4.2.2. Search for all reviews of a specific item

Initially, the query to fetch all reviews for a specific item was slower due to the absence of an index on the `itemId` field. MongoDB performed a full collection scan, leading to high execution times. To optimize this query, an index was added on the `itemId` field in the reviews collection, allowing MongoDB to quickly locate the relevant reviews.

The index was created during the products and services collection bootstrap as follows:

```
db.reviews.createIndex({ itemId: 1 })
```

The query to fetch reviews for an item is defined as:

```
"{ 'itemId': "[itemId]"] }"
```

The following image shows the execution plan without index optimization, where a full collection scan (COLLSCAN) is performed:


![alt text](./images/search_reviews_by_productId_index_01.png)

The following image shows the execution plan with index optimization, where an index scan (IXSCAN) is utilized:

![alt text](./images/search_reviews_by_productId_index_02.png)


Before optimization, the query took 353 ms to execute. After adding the index, execution time dropped to 2 ms, representing an 89.3% performance improvement.

| Metric         | Without Index | With Index | Improvement |
| -------------- | ------------- | ---------- | ----------- |
| Execution Time | 353 ms        | 2 ms       | 99.43%      |

- Without Index: MongoDB performed a `COLLSCAN`, iterating through all documents in the collection to find matches. This is inefficient for collections with a large number of reviews.
- With Index: MongoDB used an `IXSCAN`, directly accessing the documents corresponding to the indexed `itemId`, significantly reducing query execution time.

### 4.3. Oracle

#### 4.3.1. Get the orders of a specific customer

The following query retrieves orders for a specific customer using `OFFSET` and `FETCH NEXT` for pagination purposes. The
`ORDER BY` clause is crucial to guarantee a specific row order. Without it, the `OFFSET` clause will skip rows in an
arbitrary order, leading to inconsistent results during pagination.

```SQL
SELECT PUBLIC_ID, CREATED_AT, SHIPPING_CODE, TOTAL, STATUS
FROM ORDERS o
WHERE o.CUSTOMER_ID = 30003
ORDER BY o.CREATED_AT DESC
OFFSET 0 ROWS FETCH NEXT 20 ROWS ONLY
```

To improve query performance, the following composite index was created:

```SQL
CREATE INDEX index_orders_costumer_id_created_at
    ON ORDERS (CUSTOMER_ID, CREATED_AT);
```

The composite index improves performance because it:

- _Efficiently Filters Rows_: Quickly retrieves rows where `CUSTOMER_ID = 30003`.
- _Provides Pre-Sorted Data_: The rows are already ordered by `CREATED_AT DESC`, eliminating the need for an additional
  sorting step.

If we only created an index on the `CUSTOMER_ID` column, the database would still use the index to filter rows. However,
after retrieving the rows, it would need to sort them by `CREATED_AT DESC`, adding extra computational overhead.

The following image presents the execution plan without index optimization. The query performs a full table scan and
sorts the data manually, which is inefficient for large datasets.

![](images/oracle_q1_exec_plan_1.png)

The following image presents the execution plan with the composite index for optimization. The composite index allows the
query to use an Index Range Scan, retrieving rows in the desired order directly from the index. This eliminates the need
for a full table scan and sorting.

![](images/oracle_q1_exec_plan_2.png)

The following tables present the performance results for queries executed with and without the composite index.
Significant performance gains are observed when using the composite index, particularly for queries that involve larger
datasets. The index optimizes both filtering and sorting, leading to reduced execution times. However, for `CUSTOMER_ID = 
14000`, where the number of orders is smaller, the performance improvement is less noticeable. This could be attributed to
the reduced computational cost of sorting smaller result sets even without the index. Overall, the use of a composite
index proves essential for improving query efficiency, especially when handling large datasets.

_Execution results without optimization_

| where clause        | 1st execution | 2nd execution | 3rd execution | average execution time |
| ------------------- | ------------- | ------------- | ------------- | ---------------------- |
| CUSTOMER_ID = 30001 | 340ms         | 236ms         | 223ms         | 266.3ms                |
| CUSTOMER_ID = 14000 | 138ms         | 108ms         | 364ms         | 203.3ms                |
| CUSTOMER_ID = 7000  | 277ms         | 296ms         | 300ms         | 291ms                  |

_Execution results with composite index for optimization_

| where clause        | 1st execution | 2nd execution | 3rd execution | average execution time | Difference |
| ------------------- | ------------- | ------------- | ------------- | ---------------------- | ---------- |
| CUSTOMER_ID = 30001 | 279ms         | 156ms         | 221ms         | 218.6ms                | -47.7ms    |
| CUSTOMER_ID = 14000 | 344ms         | 140ms         | 225ms         | 236.3ms                | +33ms      |
| CUSTOMER_ID = 7000  | 258ms         | 94ms          | 175ms         | 175.6ms                | -115.4ms   |
