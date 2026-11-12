## Firestore
- the database for sharing between users
- uses Collection as table, Document as Row, DocumentID as Primary Key, Field as Column
- It uses String as DocumentID (PK) so we use string as our pk in venue 
- when firestore reads a venue first it creates a blank venue and then copies fields over, for this we need all fields to have a deafault class or kt won't allow blank instance

## Booking 
- use emun for booking staus cleaer to read very simlar to java enum
- booking points at venue and hostId instead of whole object to link records on firestore and rooms