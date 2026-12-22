# Hotel Reservation System (Tekion)

## Problem
Airbnb / Booking.com jaisa system:
1. Admin: hotel aur room type add/remove, price aur inventory update
2. Guest: location, beds, price, dates se search; booking create/cancel
3. Reservation history: dates, hotel, room type, price paid
4. Notifications: in-app, email, push

## Step 1: Clarifying questions
| Question | Assumption |
|---|---|
| Room type book hota hai ya specific room? | Room type. Physical room hotel check-in pe deta hai |
| Payment scope mein hai? | Nahi. Booking seedha `CONFIRMED`. Hold wala design neeche hai |
| Overbooking allowed? | Nahi. Ek room-night kabhi do baar nahi bikega |
| Cancel pe room turant wapas? | Haan. Check-in date se pehle hi cancel ho sakta hai. Refund out of scope |
| Beds filter exact ya minimum? | Minimum |
| Hotel remove ho aur bookings ho to? | Nayi booking band, purani valid rehti hain |

## Step 2: Non-functional requirements
- **Search**: availability > consistency. Thoda stale result chalega. p99 < 300 ms
- **Booking**: consistency > availability. Galat booking se fail hona better hai
- **Uptime**: 99.9%, yaani ~43 min downtime per month
- **Idempotency**: client retry se double booking nahi
- **Isolation**: notification down ho to bhi booking chale

## Step 3: Core ideas

### Booking kya consume karti hai? Room-nights
10 se 13 December = 3 nights (10, 11, 12). Check-out wali night free hai, isliye range half-open hai: `[checkIn, checkOut)`.
Available rooms = `totalRooms - sabse busy night ki bookings`.

`Room nahi bikta, room-night bikti hai`

### Do alag paths
| | Search | Booking |
|---|---|---|
| Class | `SearchService` | `ReservationService` |
| Kaam | sirf hint | final decision |
| Stale data | chalega | bilkul nahi |

Search ne room dikhaya, iska matlab guarantee nahi. Booking lock ke andar dobara check karti hai.

### No double booking
`RoomType.reserve()` ek hi lock mein check + sab nights book + price read karta hai. Ya saari nights milengi ya ek bhi nahi. Lock per room type hai, isliye alag room types ek dusre ko block nahi karte.

### Retries
Client har booking attempt ke liye ek `idempotencyKey` banata hai aur retry pe wahi bhejta hai.
- Same key, same request -> purana reservation wapas, naya room consume nahi
- Same key, alag request -> error
- Pehla attempt fail hua (sold out) -> kuch store nahi hota, usi key se dobara try kar sakte ho
- Cancel do baar -> room ek hi baar release, alert ek hi baar

## Step 4: Classes
| Class | Kaam |
|---|---|
| `Hotel`, `RoomType`, `Reservation`, `StayPeriod` | entities; inventory aur lock `RoomType` mein |
| `HotelRepository` | hotel storage, location se lookup |
| `HotelAdminService` | hotel, room type, price, inventory |
| `SearchService`, `SearchCriteria`, `SearchResult` | search |
| `ReservationService`, `BookingRequest` | book, cancel, get, history |
| `NotificationService`, `NotificationChannel` + 3 channels | notifications |

## Design patterns
| Pattern | Kahan | Kyun |
|---|---|---|
| Observer | `ReservationListener` | booking code ko notification ka pata nahi |
| Strategy | `NotificationChannel` | SMS add karna = ek nayi class + `ChannelType` mein ek value |
| Builder | `SearchCriteria` | bahut saare optional filters |
| Repository | `HotelRepository` | storage badle to services same |

State pattern jaanbujh ke nahi lagaya: sirf 2 status aur 1 transition hai, enum + `compareAndSet` kaafi hai.

## Edge cases jo bolne chahiye
- Ek guest ka check-out day = dusre ka check-in day -> allowed
- Price badla -> purani booking apna price rakhti hai (`totalPrice` booking time pe fix)
- Inventory booked rooms se neeche -> reject
- Remove aur booking ek saath -> remove `stopSelling()` bhi karta hai, isliye chalti hui booking fail hogi ya remove se pehle poori hogi
- Dusre guest ka reservation id -> "not found", taaki id leak na ho

## Scale pe kya badlega

### Assumptions (interview mein bol ke likho)
- 50k hotels x 10 room types x 365 nights = ~18 crore inventory rows, ek relational DB (sharded) mein aaram se
- 10 lakh bookings/day = ~12/s average, 10x peak = ~120/s
- 100 searches per booking = ~12k/s peak. Read heavy, isliye search alag scale hoga

### Tables
```text
hotel(id, name, location)
room_type(id, hotel_id, name, beds, price_per_night)
room_inventory(room_type_id, night, total, booked)          PK(room_type_id, night)
reservation(id, guest_id, hotel_id, room_type_id, check_in, check_out, rooms, total_price, status,
            idempotency_key)                                UNIQUE(guest_id, idempotency_key)
outbox(id, reservation_id, event_type, sent_at)
```

### Lock ki jagah DB transaction
```sql
UPDATE room_inventory
SET booked = booked + :rooms
WHERE room_type_id = :id
  AND night >= :checkIn AND night < :checkOut
  AND booked + :rooms <= total;
```
Affected rows = nights ki ginti -> reservation aur outbox row insert karke commit. Kam hui -> rollback.
Shard key `hotel_id`, taaki ek booking ek hi shard mein rahe.

### Baaki
- **Search**: Elasticsearch ya read replica + cache, inventory change events se update
- **Notification**: abhi in-memory executor hai, crash pe message kho sakta hai. Production mein outbox -> queue -> workers, retry aur dead-letter queue. Delivery at-least-once hogi, isliye event id se dedupe
- **History**: `history()` abhi saare reservations scan karta hai. DB mein `guest_id` pe index + pagination
- **Timezone**: "aaj" hotel ke timezone se nikalna chahiye. Yahan ek hi `Clock` hai

## Likely follow-ups
- **Payment ke time room hold?** Naya status `HELD` + `expiresAt` (10 min). Hold pe inventory consume, payment success pe `CONFIRMED`, expire hone pe release. Payment call kabhi lock ya transaction ke andar nahi
- **Search ke baad price badal gaya?** Request mein `expectedTotal` bhejo, match na kare to naya price dikhao
- **Overbooking 5% allow?** Check mein `total` ki jagah `total * 1.05`
- **Weekend / seasonal pricing?** `PricingStrategy`, per-night price ka sum

## Run
Repo root se:
```bash
javac -d /tmp/hotelreservation src/main/java/tekion/lld/hotelreservation/*.java
```
```bash
java -cp /tmp/hotelreservation tekion.lld.hotelreservation.Main
```

## Interview line
`Search sirf hint hai, booking sach hai. Booking room-nights consume karti hai, sab ya kuch nahi, aur idempotency key se retry safe hai.`
