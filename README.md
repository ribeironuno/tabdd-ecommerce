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

<h3> &#x1F53D; US18: As CIO, I want to know the number of site visits per day and week during the current year. </h3>

<h3> &#x1F53D; US19: As CIO, I want to know, the geographic location of visitors and the most popular pages on the site. </h3>

<h3> &#x1F53D; US20: As CIO, I want to know which pages have the highest user abandonment rates and which pages have the most users clicking the help button. </h3>

## Indexes and Optimizations Used

### MongoDB

- Search all the products of a specific category.
- Search for all reviews of a specific product.

### Oracle