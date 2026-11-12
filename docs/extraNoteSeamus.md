## Firestore
- the database for sharing between users
- uses Collection as table, Document as Row, DocumentID as Primary Key, Field as Column
- It uses String as DocumentID (PK) so we use string as our pk in venue 
- when firestore reads a venue first it creates a blank venue and then copies fields over, for this we need all fields to have a deafault class or kt won't allow blank instance

## Booking 
- use emun for booking staus cleaer to read very simlar to java enum
- booking points at venue and hostId instead of whole object to link records on firestore and rooms

## Venue 
- The class holds a real list for sports so the rest of the code and Firestore can use it directly. The converter only matters at the one point where Room saves it.

## Kotlin concepts 
- List<String> works similar to java, but is immutable and cant add to it or remove
- TypeConverter -> when room sees List<String> on field it will look for the typeconvert function for it and use it to get a string it can store, it also converts string back to list for anything else that needs it like firestore
- Flow used for a stream one by one in DAO's allows updates to come in if a booking is added etc
- Suspend used on DAO's for functions that might take a while to return, allows to run in backround without freezing screen

## DAO 
- Data access object, holds all the questions that the app can ask a table e.g. give all venues, bookings on x date