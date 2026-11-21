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
- Object is a class with exaclty one instance created auto by kotlin, like a static class in java
- return@launch : a return that leaves only the current coroutine block you name and not the whole funciton 
- Top level function : function that sits on its own field not inside a class -> useful for helper functions that don't need to remember anything 
- popUpTo(Routes.LOGIN) { inclusive = true} : remove everything back to login to stop users from pressing back and getting back to loggin screen once they signed in alraedy
- coerceIn : limited range for number choice, if its too low gives lowest allowed value, same for highest (2 - 1).ocoerceIn(2, 10) -> 2
- UTC millis date picker : Long count of milliseconds since 1970 for UTC on the day you tap. 
- LaunchedEffect(venueID) : runs a suspend function once when screen opens, composable cant call launch itself
- DatePicker with SelectableDates : SelectableDates is an interface and object : SelectableDates {..} is anonymous class. Greys out past fays with dateIsTodayOrLater.
- FlowRow with FilterChip : a row that wraps onto next line when full, holding tappable chips. enable = slot.free greys out taken hours 
- verticalScroll : makes column scrollable so screen fits in landscape. 
- copying a "by" value into local val : value made with "by collectAsState()" cant be smart cast. val hour = selectedHour can so Book click checks hour != null on copy

## PitchBookingApp vs MainActivity 
- PitchingBookingApp is the actual app itself run/wras at launch and lives as long as the app is running, builds everything the app needs
- MainActivity is just one screen host and is recreated whenever screen is opened or rotated etc 

## DAO 
- Data access object, holds all the questions that the app can ask a table e.g. give all venues, bookings on x date

## AppDatabase
- appDatabase create abstract class extending Room database itself so its abstract 
- it has two abstract functions for the venue and booking DAO with no body as the body is filled in itself in run time
- @Database enties lists all classes that become tables in the db
- @Database also has version for schema version number in relation to updates and exportSchema off skips an optional schema backup
- @TypeConverters(Converters::class) registers the Converter class made earlier for list and text so it automatically links to classes that need it 
- uses companion object for instance of database, work the same as static in java, instance belong to the class not an object 
- used synchronized to ensure only one instance of database is created initially with different threads and everything shares it once created
- if else branch returns value of executed branch like ? a : b in java, used in database to return existing database or new one if no existing 
- Context and application contexted used to give access to the apps files, lives as long as the app so never hold onto a closed screen 
- Room.databaseBuilder().build() is just rooms tool for creating a database given context, class and file name for db
- Room code generation works like springboot jpa and will scan annotations like beans and create on run time to be used

## Seeding 
- object is a class with exaclty one instance called by name like static methods in java. VenueSeeder is an example call VenueSeeder.seedIfEmpty()
- Application classes are classes Andriod auto creates on apps start before any screen, PitchbookingApp uses onCreate() to start the seeding the anroid::name line in manifest.xml makes anroid use it
- Coroutine launch with coroutineScope and Dispathcer.IO starts background tasks witout waiting for it. dispatchers is the thread pool for disk work and this is where suspend seeding functions run 
- String templates "Bad id: ${venue.id}" puts a value inside a string like + in java, used in tests for fail msg
- mutableSetOf is just like java set used for checking duplicates in tests 
- Junit tests for seeding uses assert with a message, msg comes first so we can see which check failed and which venue etc

## Data Flow and pipeline
- comparssion with springboot 
- Spring:   Client -> Controller -> Service -> Repository -> Database
- App:     Screen -> ViewModel  -> Logic   -> Repository -> DAO -> Room

## ViewModel 
- class that holds one screens data and survives screen rotation, AndriodViewModel is the version that is given the applcation and is how we reach the repossitories.
- essentially  when the screen asks for data instead of get it itself this android keeps it alive for screen 

# StateFlow and background properties 
- StateFlow is a flow that always holds one current value and the screen watches it.
- MutableStateFlow is the version we can change, the pattern is a private mutable one called _venue and a public read only one called venue 

## stateIn
- turns a flow from Room into a stateFlow^ 
- WhileSubscribed(5000) keeps it running for 5 sec after screen leaves so a ratation does not restart the query 

## ViewModelScope
- a coroutine scope that Android cancles for you when the viewmodel dies
- viewModelScope.launch{} to call suspended repository functions.
- starting a background tasks that auto cancles when screen shutsdown 

## FireStore / FireBase
- Using a NoSQL database for the firestore which will hold users, usernames, shared bookings, join request 
- it is all stored in google servers and syncs to phone auto unlike room which is local
- Note -> did not choose NoSQL over realtional like Postgres firestore just comes as noSQL instead of realtional and it fits 
- It stores Coollections which are like tables, Document which is like Row, field which is like column, and Document ID which is like PK
- AuthResult is escentaily a enum that also carries data used for Cases like Success, Email in use, No Network etc 
- FireBase Auth  is used for email and password check, Firestore (Firebase product) is used for UserId and user data
- AuthRepository is the one and only class that talks to firebase Auth and Firestore users and usernames data, this keep all the firestore code in one place
- Firebase calls like createUsrwithEmailPswd dont return answers they return a task which means this is running, result comes in later so we use .await() to run them
- .await() paused coroutines until a firebase call finishes then gives results. It saves you from writting callbacks

## FireStore Security Rules
- file that runs on googles servers and decides who can read or write each document 
- Its similar to Spring security rules on a endpoint 
- E.g. allow to create: if request.auth != null && request.auth.uid == userId;
- We allow users to read but not write usernames/{name}: as firestore has not UNIQUE like sql so they can check other names to see if it exists already 


## Differnce between .await() and coroutine 
- coroutine is a block of code that can run off main thread and pause / resume we start it with launch 
- .await() one pause point inside a coroutine that waits for a firebase task to finish and gives back the result
- .await() runs inside a coroutine 
- we use .await() as it doesn't block the thread, it can do other stuff when it waits for the return 

## Strings.xml
- R.string IDs every string in string.xml gets an int id in the generated R class, at run time phone picks the English or Irish text for that iD 