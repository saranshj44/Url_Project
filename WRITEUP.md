# Write-up: URL Shortener & Link Analytics

## How I Used AI
I initially asked the AI to provide a phase-wise implementation plan and generate the Low-Level Design (LLD) to map out the architecture before writing any code. I also had the AI list out the trade-offs for different approaches (like DB choices and short-code generation), and I finalized the design based on evaluating those trade-offs.

For instance, the AI suggested using MongoDB for higher write throughput as one of the options. I stuck with PostgreSQL instead because a relational DB handles our expected load perfectly, and having ACID guarantees makes managing state much simpler. I also decided against using random string generation for the short codes to avoid dealing with collision retries altogether.


## Top 3 Trade-offs

1. **Short-Code Generation:**
   * **Alternative:** Generating a random Base62 string.
   * **Why rejected:** Handling collisions and retry logic adds unnecessary database roundtrips.
   * **Final Decision:** I went with PostgreSQL sequence IDs + Hashids. Getting the auto-incremented ID guarantees it's unique, and Hashids gives a clean, obfuscated short-code. It takes a two-step insert, but zero collision issues.

2. **Database (PostgreSQL vs. NoSQL):**
   * **Alternative:** Redis + MongoDB setup.
   * **Why rejected:** Too much overhead. We don't need a distributed cache or a schema-less DB right now.
   * **Final Decision:** PostgreSQL with proper indexing (unique index on `short_code`, regular index on `original_url`). It handles the load perfectly and deployment stays super simple.

3. **Sync vs Async Click Tracking:**
   * **Alternative:** Pushing click events to Kafka or RabbitMQ.
   * **Why rejected:** Complete overkill for our current requirements.
   * **Final Decision:** I kept the click tracking synchronous in the DB. It's reliable, simple to debug, and keeps the overall architecture clean.

## Future Scope
If I were to put this in actual production, here is what I would add next:
- **Rate Limiting:** Definitely need some API gateway or Redis-based rate limiting so people don't spam the DB or try to brute-force the short codes.
- **Link Expiry:** Let users set an expiry date and just run a daily cron job to clean up the dead links.
- **Safe Browsing:** Hook it up with Google Safe Browsing API so we aren't generating short links for phishing sites.
- **Better Analytics:** Right now it's just a raw counter. It would be good to dump click events with IP and User-Agent into a time-series DB to actually see where the traffic is coming from.
