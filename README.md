<h1> TABDD ECOMMERCE </h1>

- [Architecture](#architecture)
- [User Stories](#user-stories)
- [Indexes and Optimizations Used](#indexes-and-optimizations-used)
  - [MongoDB](#mongodb)
  - [Oracle](#oracle)

## Architecture

<h3> Domain Model

## User Stories

<h3> &#x1F53D; US1: As an unregistered user, I want to register in the system. </h3>

<h3> &#x1F53D; US2: As a system user, I want to view all the information about a particular product. </h3>

<h3> &#x1F53D; US3: As Customer, I want to buy items. </h3>

- Acceptance Criteria: The total amount in the shopping cart must not exceed €2000, which is the maximum billing limit for each cart
- Acceptance criteria: Product ratings/comments, should be available wherever possible.

<h3> &#x1F53D; US4: As Customer, I want to know the ratings/comments of the products I intend to buy. </h3>

<h3> &#x1F53D; US5: As Customer, I want to track the current status of a specific purchase. </h3>

<h3> &#x1F53D; US6: As Warehouse Manager, I want to know which are the suppliers of the best-selling items. </h3>

<h3> &#x1F53D; US7: As Warehouse Manager, I want to know which suppliers provide the best-selling items. </h3>

<h3> &#x1F53D; US8: As Warehouse Manager, I want to know the most-voted items and their suppliers. </h3>

<h3> &#x1F53D; US9: As Warehouse Manager, I want information about products that have reached their minimum stock level, and which suppliers supply these items. </h3>

<h3> &#x1F53D; US10: As Warehouse Manager, I want information about the warehouse aisles where that currently store products with the highest number of purchase orders that received a discount greater than 20%. </h3>

<h3> &#x1F53D; US11: As Delivery Order Manager, I want the system to provide the location of orders on a specific day and time. </h3>

<h3> &#x1F53D; US12: As Delivery Order Manager, I want to know the route taken by a particular order. </h3>

<h3> &#x1F53D; US13: As Manager, I want to know all the products purchased by the customer who used the highest number of vouchers purchased. </h3>

<h3> &#x1F53D; US14: As Manager, I want to know which purchases were made between June and August 17, with a preparation time of less than 10 hours and a delivery date more than 10 days after the purchase date. </h3>

<h3> &#x1F53D; US15: As Manager, I want information about the monthly purchases volume for products stored in warehouses where stock is at least 50% above the minimum, for the year 2018. </h3>

<h3> &#x1F53D; US16: AS CIO, I want the system to keep track of product stock in real-time to provide accurate product availability information to customers. </h3>

<h3> &#x1F53D; US17: As CIO, I want to know the monthly sales trends for the 5 best-selling products over the past 6 months. </h3>

### 🔽 US18: As CIO, I want to know the number of site visits per day and week during the current year.

To fulfill this user story, an endpoint was implemented that listens to frontend requests and records each site visit in a MongoDB collection, every time the user enters a new page.

The backend processes the data and stores it in MongoDB. MongoDB it was choosen due to is capacity of scalling due to the distributed aspect of it where it is veru suitable taking in consideration this is an e-commerce application where users can access the application from all the world. Also, there is the **fault tolerance** aspect that mongo brings with the distributed aspect. One drawback could be the concurrency and some data could be lost, but taking in consideration this is not a sensite information.

#### Document Collection

The data for each visit is stored in a simple format as shown below:

```json
{
    "page": "product/iphone-123",
    "latitude": -70.856077,
    "longitude": 42.848447
}
```

The logic to respond to the user story is inspire on the computed logic pattern, where we will be calculating over the time the new daily and weekly visits, each day. Doing this we introduce a controlled redundancy in order to facilitate the retrieve process afterwards. The logic is to avoid overloading the database by constantly grouping visits, and so in a more automatic way, there is an automatic action that is triggered every day at 00:00 and its function is to calculate the day's visits and update the document that covers every day and every week. 

The design aligns with the `Aggregation Model pattern`, enabling all necessary data to be fetched in a single request. This approach satisfies the user story requirement to provide daily and weekly metrics for the entire year. Below is an example of the aggregated document:

```json
{
  "_id": 2023,
  "todayVisits": 550,
  "totalYearVisits": 198063,
  "dayDates": [
    {
      "date": {
        "$date": "2023-01-01T00:00:00.000Z"
      },
      "dayNumber": 1,
      "visits": 718
    },
    {...}
  ],
  "weeklyVisits": [
    {
      "startDate": {
        "$date": "2023-01-01T00:00:00.000Z"
      },
      "endDate": {
        "$date": "2023-01-07T00:00:00.000Z"
      },
      "weekNumber": 1,
      "visits": 3707
    },
    {...}
  ]
}
```

MongoDB Document Size Validation

To ensure the document remains under MongoDB’s 16MB size limit, a test script was created to generate and validate the document size. The results confirm the approach is viable:

```json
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

This approach balances network efficiency with computational load, prioritizing a pre-aggregated format for easy retrieval.

Visualization

On the frontend, the CIO can toggle between daily and weekly views to display visit metrics. The backend response is pre-aggregated, allowing the frontend to render the data immediately without additional processing. The following visualizations showcase the daily and weekly metrics:
	•	Daily View: Displays visits per day.
	•	Weekly View: Summarizes visits for each week.

This seamless integration ensures the CIO can quickly access actionable insights.

![alt text](image.png)

![alt text](image-1.png)


<h3> &#x1F53D; US19: As CIO, I want to know, the geographic location of visitors and the most popular pages on the site. </h3>

<h3> &#x1F53D; US20: As CIO, I want to know which pages have the highest user abandonment rates and which pages have the most users clicking the help button. </h3>

## Indexes and Optimizations Used

### MongoDB

- Search all the products of a specific category.
- Search for all reviews of a specific product.

### Oracle