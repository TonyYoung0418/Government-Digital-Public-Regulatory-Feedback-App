# [G16 - My Digital Feedback] Report

## Table of Contents

1. [Team Members and Roles](#team-members-and-roles)
2. [Summary of Individual Contributions](#summary-of-individual-contributions)
3. [Application Description](#application-description)
4. [Application UML](#application-uml)
5. [Code Design and Decisions](#code-design-and-decisions)
6. [Parser](#parser)
7. [Implemented Features](#implemented-features)
8. [Testing Summary](#testing-summary)
9. [Summary of Known Errors and Bugs](#summary-of-known-errors-and-bugs)
10. [Team Management](#team-management)
11. [Conflict Resolution Protocol](#conflict-resolution-protocol)

## Administrative

*Instruction: please place the CORRECT link to your firebase repository here (with comp21006442@gmail.com added as an Editor)*

- Firebase Repository Link: <insert-link-to-firebase-repository OR write "I do not use Firebase"> // TODO
   - Confirm: [X] I have already added comp21006442@gmail.com as a Editor to the Firebase project prior to due date.
- Two user accounts for markers' access are usable on the app's APK (do not change the username and password unless there are exceptional circumstances. Note that they are not real e-mail addresses in use):
   - Username: comp2100@anu.edu.au	Password: comp2100 [X] // TODO: check if done
   - Username: comp6442@anu.edu.au	Password: comp6442 [X] // TODO: check if done

## Team Members and Roles
The key area(s) of responsibilities for each member

| UID        |     Name      |                                       Role |
|:-----------|:-------------:|-------------------------------------------:|
| [u7896083] |  [Feiran Wu]  |              [Data Uploader and UI tester] |
| [u7952272] | [Yijia Wang]  |        [UI, Parser and tokenizer designer] |
| [u8022117] | [Yixiao Zhao] | [Data Designer, slides and video designer] |
| [u7954427] | [ChenXu Yang] |            [UI designer and report writer] |
| [u7985777] |  [Zhihao Li]  |          [LLM designer and backend tester] |


## Summary of Individual Contributions

Specific details of individual contribution of each member to the project.

*[Summarise the contributions made by each member to the project, e.g. code implementation, code design, UI design, report writing, etc.]*

*[Code Implementation. Which features did you implement? Which classes or methods was each member involved in? Provide an approximate proportion in pecentage of the contribution of each member to the whole code implementation, e.g. 30%.]*

1. **UID u7985777, Name Zhihao Li**  I have 20% contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature 
    1. LLM surprised feature - [Package ai](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/ai?ref_type=heads), [Class LLMClientFactory](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/factory_observer/LLMClientFactory.java?ref_type=heads), [Class ChatAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/ChatAdapter.java?ref_type=heads), and [Class ChatActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/ChatActivity.java?ref_type=heads)
    2. Interact-Micro - [Class FeedbackDetailActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/FeedbackDetailActivity.java?ref_type=heads), [Class FeedbackAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/FeedbackAdapter.java?ref_type=heads)

    - UI Design
    [Class CommentAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/CommentAdapter.java?ref_type=heads)

    - Another class <br>
    [RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads) provides methods to create (createRegulation), read (getRegulationById/getAllRegulations), update (updateRegulation), and delete (deleteRegulation) regulation records, leveraging an in-memory AVL tree via Firestore’s DaoRepository

- **Code and App Design** 
    - **Design Patterns**
      - **Factory & Strategy:** `LLMClientFactory` produces `ILLMClient` instances (e.g. `GeminiClient`), and the `ILLMClient` interface lets you swap LLM back-ends without changing call sites. :contentReference[oaicite:0]{index=0}
      - **Adapter & Observer:** `ChatAdapter` renders `Message` objects in a `RecyclerView`, while `ChatActivity` observes a `LiveData<List<Message>>` to update the UI on new messages. :contentReference[oaicite:1]{index=1}:contentReference[oaicite:2]{index=2}
      - **Command & Memento (Like):** The like-button’s click listener encapsulates the “toggle” action, and `SharedPreferences` stores each item’s liked state and count. :contentReference[oaicite:3]{index=3}:contentReference[oaicite:4]{index=4}

    - **Data Structures**
        - **`List<Message>` & `StringBuilder` **for assembling and storing chat history.
        - **`JSONObject` / `JSONArray`** for LLM API payloads.
        - **`List<FeedbackData1>` & primitives** for feedback items, with `boolean` isLiked and `int` likeCount in `SharedPreferences`. :contentReference[oaicite:5]{index=5}

    - **UI Components**
        - **Chat Screen:**
            - `activity_chat.xml`: `RecyclerView`, `EditText`, `Send` button; newest messages “stackFromEnd.”
            - `item_chat_message*.xml`: user vs. AI bubbles with gravity and themed backgrounds.
        - **Feedback List:**
            - `item_feedback.xml`: content, timestamp, user, like-count TextViews and a toggle ImageButton.
            - Detail view (`activity_feedback_detail.xml`) shows full feedback in a `CardView`. :contentReference[oaicite:6]{index=6}

    - **Tools & Frameworks**
        - Android Studio Layout Editor, RecyclerView + LinearLayoutManager, Material-style drawables, SharedPreferences, LiveData/ViewModel, Toasts, and JSON parsing.

 <br><br>

2. **UID u8022117, Name Yixiao Zhao**  I have 20% contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature
    1. Data-Profile - [Class Profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Profile_activity.java?ref_type=heads), [Admin_Profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Admin_Profile_activity.java?ref_type=heads), [EditProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/EditProfileActivity.java?ref_type=heads), and [Class UserAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/UserAdapter.java?ref_type=heads)
    2. Data-Deletion - [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads), [Class FeedbackService only addFeedback() and deleteFeedback()](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads), [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads)
    3. Privacy-Visibility - [Class PrivateProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/PrivateProfileActivity.java?ref_type=heads)

    - Another class<br>
    [Class CategoryService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/CategoryService.java?ref_type=heads) <br>
    [Package model](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/model?ref_type=heads)
    1. DataItem.java
    Base class providing a numeric id field with its getter/setter, extended by all other data model classes.

    2. AccountData.java
    Extends DataItem to represent a user account with name, email, password, and a login method for credential checks.

    3. AdminData.java
    Subclass of AccountData for administrator accounts; inherits all fields and behaviors without adding new ones.

    4. UserData.java
    Extends AccountData, adding phoneNum, introduction, profileIsPrivate, and a local-only profileImageId (excluded from Firestore).
    
    5. CategoryData.java
    Represents a regulation category, with categoryName, imgName, and description; stores only category IDs and metadata.

    6. RegulationData.java
    Models a regulation item, including regulationName, categoryID, and content (full text of the regulation).

    7. FeedbackData1.java
    Represents user feedback on a regulation, containing regulationID, content, isPublic, timestamp, userID, a list of CommentData, and likes.

    8. CommentData.java
    Models a comment on feedback, with feedbackID, content, timestamp, and userID.

- **Code and App Design**
    - **Services**
    - `UserService.deleteUser(userId, onSuccess, onFailure)` handles account removal in Firestore.
    - `FeedbackService.deleteFeedback(feedbackId)` removes an item.
    - `CategoryService.getAllCategories()` retrieves all regulation categories in sorted order by ID (in-order traversal of the in-memory AVL tree).
    - **UI & Flow**
        - **ProfileActivity**
            - Shows user info, “Edit”, “Delete”, privacy toggle
            - Edit → `EditProfileActivity` → `updateUser()`
            - Delete → confirmation dialog → `deleteUser()` → back to login
            - Toggle → `setUserPrivacy()` → toast
        - **AdminProfileActivity**
            - Same as Profile but for any user
        - **PrivateProfileActivity**
            - Placeholder screen when profile is private
        - **Delete Account**
            - “Delete” button in `ProfileActivity` → confirmation `AlertDialog`.
            - On confirm: call `deleteUser()`, then navigate to login/home.
        - **Delete Feedback**
            - Delete icon or swipe in feedback list → call `deleteFeedback()`.
        - **Tools & Frameworks**
            - RecyclerView + Adapter for feedback list with delete action
  
- **Others**: 
    - Prepare the slides and videos of features. 
    - Create the local datasets of general user, admin, comments, feedbacks and comments for upload to firebase.
<br><br>

3. **UID u7896083, Name Feiran Wu**  I have 20% contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature 
    1. DataStream - [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads)
    2. LoadShowData - [Package data](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/data?ref_type=heads)
    3. UI-Test - [Package activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/androidTest/java/com/example/myapp/view/activity?ref_type=heads)

    - Another class<br>
    1. [Class LocalData](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/LocalData.java?ref_type=heads) initialize and hold a map of DaoRepository instances for each Firestore collection (regulations, feedbacks, comments), and exposes a generic getRepo(collectionName) method to retrieve the appropriate repository at runtime.
    2. [Class Upload](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/Upload.java?ref_type=heads) invokes UploadManager.init(this) to kick off any necessary data‐upload setup when the app process starts.
    3. [Class UploadManager](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/UploadManager.java?ref_type=heads) Provides a static init(Context) method that checks a shared‐preferences flag to determine if initial data upload to Firestore has already occurred; if not, it sequentially runs various *DataUploader classes (e.g. AdminDataUploader, RegulationDataUploader) to load XML/JSON data and then marks the upload as completed.
    4. [Class AdminRepository](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/repository/AdminRepository.java?ref_type=heads) Concrete subclass of DaoRepository<AdminData> targeted at the admins (or accounts) collection; provides the same repository functionality tailored to AdminData entities.
    5. [Class DaoRepository](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/repository/DaoRepository.java?ref_type=heads) manages CRUD operations for any DataItem subtype in Firestore, maintains an in-memory AVL tree mirror of the collection for fast lookups and ordered traversal, and synchronizes changes between local state and Firestore.
    6. [Class UserRepository](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/repository/UserRepository.java?ref_type=heads) Concrete subclass of DaoRepository<UserData> configured for the users collection; inherits all generic CRUD, search, and traversal logic specialized to UserData objects.

    - Design Pattern Encapsulation
    1. [Class RepositoryFactory](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/factory_observer/RepositoryFactory.java?ref_type=heads): Creates and manages repository objects for Firestore interactions, supporting singleton (AdminRepository, UserRepository) and generic (DaoRepository) instances.
    2. [Class DataSourceFactory](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/factory_observer/DataSourceFactory.java?ref_type=heads): Creates DataSource objects for loading and parsing XML data, supporting file-based (XmlDataSource) or streaming (StreamDataSource) modes.

- **Code and App Design**
    - Designed and implemented the DataStream module for streaming data loading, leveraging XmlDataSource and StreamDataSource to support on-demand pagination, reducing memory usage and startup time.
    - Introduced the Factory Pattern (DataSourceFactory) to unify the creation of file-based and stream-based data sources, enhancing system flexibility for future formats (e.g., JSON, network).
    - Developed the LoadShowData service layer to bind paginated data to the UI via LiveData and a RecyclerView adapter, enabling seamless pagination and automatic UI updates.
    - Applied Single Responsibility and Observer design principles to separate parsing, loading, and display concerns, improving code maintainability and testability.
    - Leveraged ActivityScenarioRule to instantiate each Activity in isolation, then employed Espresso’s onView(withId(...)) and matches(isDisplayed()) checks to verify that all UI widgets—including input fields, buttons, and menus—render correctly.
    - Simulated valid and invalid user inputs (e.g. profile edits with good vs. bad IDs), asserting both success and error toasts to confirm feedback mechanisms function as intended.
    - Exercised navigation flows by tapping buttons, invoking deep-link intents, and triggering back-press events; for instance, validating that the “Add” action in the search screen produces the expected log entry and clean activity finish.
    - Used RecyclerViewActions to scroll through lists, select items, and trigger click listeners on adapter views—asserting proper data binding, empty-state placeholders, and downstream UI transitions.
    - Integrated UiAutomator’s Device.wait() alongside Espresso to reliably detect transient toasts and asynchronous UI states, ensuring test stability across various timing scenarios.
    - Structured tests to focus solely on view-layer behavior—separating UI validation from service and repository logic—to guarantee that front-end interactions are robust before deeper integration.


4. **UID u7954427, Name Chengxu Yang**  I have 20% contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature 
    1. LogIn - [Class LoginActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/LoginActivity.java?ref_type=heads)
    2. Search-Filter - [Class Search_Activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Search_Activity.java?ref_type=heads), [Class RegulationService only functions getRegulationsByCategories() and searchRegulations()](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads)

    - UI Design
    1. [Class UserDashboardActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/UserDashboardActivity.java?ref_type=heads)
    2. [Class AdminDashboardActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AdminDashboardActivity.java?ref_type=heads)
    3. [Class RegulationsActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/RegulationsActivity.java?ref_type=heads)
    4. [Class RegulationDetailActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/RegulationDetailActivity.java?ref_type=heads)
    5. [Class MyFeedback_Activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/MyFeedback_Activity.java?ref_type=heads)
    6. [Class BrowseActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/BrowseActivity.java?ref_type=heads)
    7. [Class AddRegulationActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AddRegulationActivity.java?ref_type=heads)
    8. [Class AdminRegulationAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/AdminRegulationAdapter.java?ref_type=heads)
    9. [Class RegulationAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/RegulationAdapter.java?ref_type=heads)
    10. [Class FeedbackDataAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/FeedbackDataAdapter.java?ref_type=heads)
    11. [Class FeedbackAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/FeedbackAdapter.java?ref_type=heads)

    - Another class<br>
    1. [Class AuthService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/AuthService.java?ref_type=heads) handles user authentication by querying the Firestore accounts collection with provided email and password, invoking a callback with the login result (success flag, admin status based on ID range, user ID, and name).
    2. [Class CommentService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/CommentService.java?ref_type=heads) manage CommentData, backed by an in-memory AVL tree synchronized with Firestore via DaoRepository; provides methods to retrieve all comments in sorted order (getAllComments), find a specific comment by ID (getCommentById), and add new comments (addComment).

- **Code and App Design**
  - Login
    - **Activity:** `LoginActivity` handles email/password input, validates fields, invokes `AuthService.login()`, stores `user_id`, `is_admin`, `user_name` in `SharedPreferences`, and routes to `UserDashboardActivity` or `AdminDashboardActivity`. :contentReference[oaicite:0]{index=0}:contentReference[oaicite:1]{index=1}
    - **UI:** `login_activity.xml` with two `EditText`, a `Button`, and error/toast feedback.

  - Search & Filter
    - **Activity:** `Search_Activity` uses an `EditText` for text search and `ChipGroup` for category filters; listens to text changes and chip toggles, calls `RegulationService.searchRegulations()`, and updates a `RecyclerView` via `RegulationAdapter`. :contentReference[oaicite:2]{index=2}:contentReference[oaicite:3]{index=3}
    - **UI:** `activity_search.xml` with `Toolbar`, `RecyclerView`, `ChipGroup`, and clear buttons.

  - Front-end Screens
  - User Dashboard:
      - Cards for Profile, My Feedback, Browse, Search and AI Chat button.
      - Reads `user_id` from `SharedPreferences`; click listeners start respective activities.
  - Admin Dashboard:
      - Similar cards plus a `BarChart` summarizing feedback per regulation.
      - Uses `FeedbackService` & `RegulationService` to fetch data and MPAndroidChart for visualization.
  - Browse:
      - Category icons navigate to `RegulationsActivity` with category ID.
  - Regulations List:
      - Fetches all regs via `RegulationService.getAllRegulations()`, filters by category, binds to `RecyclerView`.
  - Regulation Detail:
      - Displays reg info and feedback list; uses `FeedbackService` + LiveData; allows submitting new feedback.
  - My Feedback:
      - Lists current-user feedback via `FeedbackService.getAllFeedbackByOneUser()`.
  - Add Regulation:
      - Form to input ID/name/category/content; computes new ID, calls `RegulationService.addRegulation()`.
  - RegulationAdapter
      - Binds `RegulationData` to `item_regulation.xml` in a `RecyclerView`, handles taps to open details.
  - AdminRegulationAdapter  
      - Binds `RegulationData` to `item_admin_regulation.xml`, adds edit/delete buttons with confirmation dialogs via listener callbacks.
  - FeedbackDataAdapter  
      - Uses a `BaseAdapter` to bind `FeedbackData1` to `list_item.xml`, supports inline edit and delete through `AlertDialog`.

- **Others**:
    - Write the parts of Application Description, Code Design and Decisions, Implemented Features, and Surprise Feature in the report.


5. **UID u7952272, Name Yijia Wang**  I have 20% contribution, as follows: <br>
- **Code Contribution in the final App**
    - Feature
    1. Search - [package parser](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/parser?ref_type=heads), [package search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/search?ref_type=heads)
    2. Data-Graphical - [Class ChartDetailActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/ChartDetailActivity.java?ref_type=heads)

    - UI Design
    1. [Class UserSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/UserSearchActivity.java?ref_type=heads)
    2. [Class FeedbackSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/FeedbackSearchActivity.java?ref_type=heads)
    3. [AdminRegulationSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AdminRegulationSearchActivity.java?ref_type=heads)

    - Another class<br>
    [Class item_user](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/item_user.java?ref_type=heads) enables an edge-to-edge UI layout by applying system window insets as padding to the root view, ensuring content displays correctly under status/navigation bars.<br>
    [Package util](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/util?ref_type=heads)
    1. CategoryMapper.java
    Utility for bidirectional mapping between category IDs and names; maintains static ID_TO_NAME_MAP and NAME_TO_ID_MAP and exposes getCategoryName(int)
    and getCategoryId(String) lookup methods.

    2. RegulationParser.java
    Parses regulation data from JSON resources (R.raw.regulations) into a List<RegulationData> by reading the raw file, constructing a JSON object/array, and delegating to RegulationDataParser.
    
    3. FeedbackSimulator.java
    Simulates toggling a single FeedbackData1 instance in Firestore every 3 seconds: on each tick it alternately calls addFeedback() and deleteFeedback() on a provided FeedbackService.

    4. AVLTree.java
    Self-balancing binary search tree for DataItem objects, tracking its size; supports insert, delete, search, and inOrder() traversal with automatic rotations to maintain AVL balance.

- **Code and App Design**
    - all parsing and tokenizing design are all located in [Parser](#parser)
    - Data-Graphical
      **`ChartDetailActivity.java`** loads feedback & regulation lists via `FeedbackService` and `RegulationService`, builds a map of feedback counts per regulation, then feeds `BarEntry` + labels into an MPAndroidChart `HorizontalBarChart`. 
      **`loadChart()`**:
      1. Fetch all `FeedbackData1` and `RegulationData`.
      2. Tally counts in `Map<Integer,Integer> feedbackCount`.
      3. Build `List<BarEntry>` & `List<String>` for chart data.
      4. Configure `BarDataSet`, disable value labels, set bar width.
      5. Customize X-axis (position, rotation, `IndexAxisValueFormatter`) and disable right axis.
      6. Animate and invalidate chart.
    - **UI**
      - `activity_chart_detail.xml` hosts a full-screen `HorizontalBarChart` with toolbar back arrow.
        - Single-tap → zoom in; double-tap → zoom out (via `OnChartGestureListener`).
        - “I” / “O” keys also control zoom
      - UserSearchActivity (`activity_user_search.xml`)
        - EditText + Clear button for dynamic text search.
        - RecyclerView with `UserAdapter`; `TextView` hint for no matches.
        - TextWatcher filters via `UserDataSearcher`, adapter updates in real time.
      - FeedbackSearchActivity (`activity_feedback_search.xml`)
          - EditText + Clear for delayed search (500 ms).
          - ListView with `FeedbackDataAdapter`; hides edit/delete for search mode.
          - `Handler` + `Runnable` for debounce; `FeedbackSearcher` filters list.
      - AdminRegulationSearchActivity (`activity_admin_regulation_search.xml`)
          - Toolbar, EditText, Clear, Add button.
          - RecyclerView with `AdminRegulationAdapter` supporting item click, edit, delete (confirmation dialog).
          - TextWatcher filters via `RegulationDataSearcher`.
- **Others**:
    - Design the grammar and write the Parser part in the report.


## Application Description


**Digital Public Regulation Feedback Portal** is an Android application designed to provide a transparent, interactive platform for public feedback on government regulations. Citizens can browse, comment, and discuss regulations, while maintaining control over their privacy. Administrators are granted tools to manage regulations and respond to feedback effectively.

Upon launch, users are presented with a **login screen** where they authenticate using their email and password. All account data is stored in Firebase Firestore.

- If the user ID falls within the normal user range (10010–19999), the app directs them to the **User Interface**.
- If the account is within the admin range (10000–10009), they are taken to the **Admin Interface**.

![img_2.png](img_2.png)

###  User Interface Features

Once logged in as a user, the interface contains four primary modules:

![img_3.png](img_3.png)

1. **My Profile**  
   Displays user information including an auto-generated avatar, username, phone number, email, password, introduction, and a privacy toggle. Users can edit all fields except the avatar. Changes are synced to Firebase in real-time.
    
    ![img_4.png](img_4.png)
    ![img_8.png](img_8.png)

2. **My Feedback**  
   Shows all feedback previously submitted by the user. Users can edit or delete any of their feedback entries.

    ![img_5.png](img_5.png)

3. **Browse All Regulations**  
   Regulations are categorized into six predefined groups (e.g., Health, Education, Work). Users can view details, post feedback, and comment under each regulation.
    
    ![img_6.png](img_6.png)
    ![img_7.png](img_7.png)

4. **Search Regulations**  
   Users can search regulations using keywords and filter results by category. They can also post feedback and comments from the search results.

    ![img_9.png](img_9.png)

In feedback and comment sections, the author's username is shown. Tapping on it leads to their profile page unless the profile is set to private, in which case the access is denied.

---
### Admin Interface Features

Once logged in as an admin, the dashboard provides access to four primary modules, along with a regulation feedback chart:

![img_10.png](img_10.png)

1. **Feedback**  
   Allows admins to search and manage all user-submitted feedback. Feedback can be searched using keywords, usernames, or other suggested filters displayed in the search bar.

![img_12.png](img_12.png)

2. **Regulations**  
   Enables browsing and management of all regulations. Admins can search regulations by title, category (e.g., Health, Education, Work), or keywords, with helpful prompts provided for effective searching.

![img_13.png](img_13.png)

3. **Search (Find User)**  
   Lets admins search for users using criteria such as username, user ID, or email. Search suggestions and placeholders guide efficient user lookup.

![img_14.png](img_14.png)

4. **Feedback Chart**  
   A visual chart at the bottom of the admin dashboard displays the number of feedback entries for each regulation, helping admins monitor engagement across each regulations.

![img_15.png](img_15.png)![img_16.png](img_16.png)

**Interactive Features:**

- Click any part of the chart to view detailed feedback counts for that regulation.
- Press **“I”** to zoom in for more detail, or **“O”** to zoom out for a broader view.

---

##  Problem Statement

Current methods for collecting public feedback on regulations often suffer from high access barriers, limited interactivity, and lack of transparency. There is no unified, accessible platform for citizens to participate in policy discussions, especially concerning local or community regulations.

**This app aims to:**
- Create a transparent bridge between government and citizens;
- Support privacy-aware, authenticated feedback and commenting;
- Provide administrators with tools to review and respond to public input;
- Encourage higher engagement in community-level policy-making.

---

##  Use Cases & Examples

###  Target Users

- **The General Public**: Citizens interested in browsing and responding to social, legal, and community regulations.
- **Administrators**: Government staff responsible for reviewing feedback, managing regulations, and communicating with users.

---

###  General User Examples

**Example 1: Ms. Chen wants to provide feedback on a recent health policy.**
- She logs in the user dashboard using her email and password;
- She finds the “Health” category under **Regulations**, enter and opens a recent regulation;
- Submits her feedback using the provided form;
- She can later edit or delete it in **My Feedback**;
- Other users can like or comment on her feedback.

**Example 2: Mr. Wang sees an interesting comment and wants to view the user’s profile.**
- If the profile is public, he is redirected to the profile page after clicking;
- If the profile is private, access is denied with a prompt message.

---

###  Admin Examples

**Example 3: Admin Mr. Liu wants to moderate feedback on a regulation.**
- He logs into the admin dashboard using his email and password;
- Searches for the regulation by title or ID under **Regulations**;
- Views feedback and responds under that regulation to relevant comments;
- Can delete inappropriate feedback if necessary.

**Example 4: Admin Ms. Zhang wants to review a user's full profile.**
- She logs into the admin dashboard using her email and password;
- Enters the **Search** module and use the ID or name search to locate the user;
- Regardless of privacy setting, the profile will always be shown since Ms. Zhang is an Admin;
- She can review all submitted feedback and comments.


<hr> 

### Application UML

![Myapp_UML.png](Myapp_UML.png)

<hr>

## Code Design and Decisions

### Data Structures
*We used the following data structures in my project:*

### 1. AVL Tree

**Objective:**  
Used as a local, ordered cache for Firestore collections (such as regulations, feedback, and comments), ensuring O(log n) for insert, delete, and search operations.

**Code Locations:**
- `util/AVLTree.java`: full implementation of a self-balancing tree
- Constructed and used in `DaoRepository<T>` via `insertNode`, `deleteNode`, `searchNode`, `inOrder`
- Accessed through `LocalData.getRepo(...)` in services such as `FeedbackService`, `RegulationService`, `CommentService`

**Reasons:**
- Balanced search for high-performance local queries
- In-order traversal supports sorted RecyclerView display
- Provides fast offline access and reduces reliance on Firestore latency

**Why Not Red-Black Tree?**
    - Slightly less balanced → marginally slower lookups.
    - Implementation complexity similar, but AVL’s simpler balance condition makes reasoning about height easier.

**Why Not B-Tree?**
    - B-trees are optimized for block-oriented secondary storage (disk pages). They reduce disk I/O by packing multiple keys per node.
    - In an in-memory context, B-tree node overhead and pointer management outweigh benefits. Pointer chasing in memory favors binary trees.

### 2. HashMap (Bi-Directional)

**Objective:**  
Used for category ID ↔ category name mapping to support filtering, display, and search functionality.

**Code Locations:**
- `util/CategoryMapper.java`: defines `ID_TO_NAME_MAP` and `NAME_TO_ID_MAP`
- Referenced in `Search_Activity`, `RegulationAdapter`, `RegulationDetailActivity`

**Reasons:**
- Constant-time O(1) lookup
- Centralized mapping avoids duplication
- Thread-safe after initialization (read-only access)

**Why not alternatives?**
- **List or ArrayList of pairs:** Requires O(n) search for ID or name lookups.
- **Enum with switch statements:** Harder to maintain and extend, not data-driven.
- **TreeMap:** O(log n) lookups, slightly slower for our small fixed set of categories.

### 3. CopyOnWriteArrayList

**Objective:**  
Stores feedback listeners and ensures thread-safe add/remove operations.

**Code Locations:**
- In `FeedbackService.java`, defined as `private final List<FeedbackListener> listeners = new CopyOnWriteArrayList<>();`

**Reasons:**
- Safe iteration during concurrent modifications
- Suitable for small listener sets with frequent reads

**Why not alternatives?**
- **SynchronizedList (Collections.synchronizedList):** Requires external synchronization during iteration, more error-prone.
- **ConcurrentLinkedQueue:** Queue semantics not needed; ordering and random removal harder.

### 4. SharedPreferences

**Objective:**  
Stores lightweight local data such as login session and per-feedback like status.

**Code Locations:**
- `LoginActivity`: stores `user_id`, `is_admin`, etc.
- `FeedbackAdapter`: stores `liked_<id>`, `count_<id>`

**Reasons:**
- Easy to use, no network required
- Enables instant UI reflection of user actions

**Why not alternatives?**
- **File storage (JSON/XML):** Manual parsing, no built-in change notifications.

### 5. ArrayList / List<T>

**Objective:**  
Used for ordered UI display data such as feedback and comment lists.

**Reasons:**
- Fast access and iteration
- Integrates smoothly with RecyclerView and Firestore serialization

**Why not alternatives?**
- **LinkedList:** Higher memory overhead and poor cache locality; random access is O(n).

<hr>

### Design Patterns
*[What design patterns did your team utilise? Where and why?]*

### 1. Singleton Pattern

**Objective:**  
Ensures services like `AuthService`, `UserRepository`, and `AdminService` are globally unique.

**Code Locations:**
- All service classes implement `getInstance()` and private constructors

**Reasons:**
- Avoids duplicate Firestore listeners
- Centralizes configuration and state
- Saves memory in Android's limited resource environment

### 2. Factory Pattern

**Objective:**  
Abstracts the creation of different types of repositories and hides generic complexity.

**Code Locations:**
- `RepositoryFactory.java`: provides static methods `getDaoRepository(...)`, `getUserRepository()`, `getAdminRepository()`

**Reasons:**
- Promotes extensibility (adding new types requires minimal change)
- Improves readability by simplifying client code

### 3. Observer Pattern

**Objective:**  
Automatically updates the UI when feedback or other data changes.

**Code Locations:**
- `FeedbackService`: exposes `LiveData<List<FeedbackData1>>` and `FeedbackListener`
- Observed in `RegulationDetailActivity` using `observe(...)`

**Reasons:**
- Seamlessly binds data to lifecycle-aware components
- Eliminates the need for manual polling

### 4. MVC Architecture

**Objective:**  
Separates the data (Model), UI (View), and logic (ViewModel/Service) layers.

**Reasons:**
- Enhances maintainability
- Easier to test individual components
- Aligns with Android Jetpack architecture guidelines

<hr>

### Parser

### <u>Grammar(s)</u>
*[How do you design the grammar? What are the advantages of your designs?]*
*If there are several grammars, list them all under this section and what they relate to.*

Production Rules:
```
Grammar:

<query>          := <search_command> | <greeting> | <fallback>
<search_command> := "search" <collection> <field_value_pair> { ("and" | "or") <field_value_pair> }
                 | "find" <value>+
                 | "show all"
<field_value_pair> := "by" <field> "=" <value>
<collection>     := "regulation(s)?" | "account(s)?" | "feedback" | "user(s)?"
<field>          := "id" | "name" | "content" | "email" | "category" | "userid" | "regulationid"
<value>          := <word>+ | <quoted_string>
<quoted_string>  := '"' <word>+ '"' | '\'' <word>+ '\''
<greeting>       := <greet> <noun>
<greet>          := "hello" | "hi" | "hey"
<noun>           := "there" | "user" | "admin"
<fallback>       := arbitrary VALUE tokens
```

### <u>Tokenizers and Parsers</u>

*[Where do you use tokenisers and parsers? How are they built? What are the advantages of the designs?]*

The team implement a Tokenizer and Parser under parser package to convert raw user queries into normalized command strings,
which are then used by data searchers classes under search package to filter records.
This modular approach supports robust and user-friendly searching for both admins and users port across regulations,
user profiles, and feedback entries to search results.

Under Parser Package:
Code: [Class Parser](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Parser.java?ref_type=heads)
Code: [Class Token](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Token.java?ref_type=heads)
Code: [Class TokenType](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/TokenType.java?ref_type=heads)
Code: [Class Tokenizer](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Tokenizer.java?ref_type=heads)

The 'Tokenizer' Design:
The Tokenizer breaks input into categorized tokens such as SEARCH, FIELD, COLLECTION, VALUE, QUOTED_VALUE, etc.
It handles:
- Plural normalization for terms like "users", "user", or "regulations" and "regulation".
- Support for quoted multi-word values (e.g., "James Smith")
- Recognition of conjunctions and disjunction ("and", "or")
- All to lower case search with no ambiguity
- Greetings for AI

The 'Parser' Design:
The Parser consumes these tokens and outputs a command string in a consistent format allowing user to search:
e.g.
- search users by name james or id 10003
- show all
- find 10009
- admin10009
- search users by name 'joshua smith'
- search users by name "james william" .etc.

It supports:
- Structured search queries with field-value pairs and conjunctions
- Greetings like “hi admin” for AI
- "show all" commands
- Fallbacks for single-value input (numeric → ID search; text → free-text search)
- Flexible "find" commands (e.g., find Alice 10003)
- Quoting "" and ''

Advantages:

Separation of Concerns: Parsing and search logic are decoupled, improving clarity and testability for later use.

Extensibility: New fields and commands can be added by updating grammar rules or expanding token types easily.

Robustness: Built-in fallbacks make the system resilient to incomplete or ambiguous input.

Consistency: Unified output ensures all searchers interpret commands uniformly.
<hr>

### Others

*[What other design decisions have you made which you feel are relevant? Feel free to separate these into their own subheadings.]*

- Free-Text Fallbacks:
  To support user-friendly search, the parser includes intelligent fallback mechanisms.
  If a user types only a number, the parser assumes it's an ID search.
  If the input is a single non-numeric word, it's treated as a general free-text search.
  These fallbacks allow users to search without needing to know the exact syntax, enhancing usability.

- Unified Command Format
  All parser outputs follow a consistent structure (e.g., "search users by name james or id 10003"),
  which makes it easy for RegulationDataSearcher, UserDataSearcher, and FeedbackSearcher to extract field conditions
  and apply either 'AND' or 'OR' logic accordingly, making search function more user-friendly.
  This approach also enhances code reuse and consistency.

- 'AND' and 'OR' Logic
  Searchers default to AND logic (all field conditions must match) unless "or" is explicitly detected in the command string.
  For example:
  search users by name james smith and id 10003 would return nothing as no user is named James Smith with id 10003 simultaneously.
  search users by name james smith or id 10003 would return 2 users (user named James Smith and user with id 10003).
  search users by name james smith or name joshua davis and id 10000 would return 3 users (user named James Smith, user named Joshua
  Davis and user with id 10000)...

- Extensibility
  The grammar and tokenizer are designed to be easily extended.
  Only minimal changes would be required when adding new collections, fields, or keywords is necessary.
  This scalability ensures the system can evolve as the application grows.

- Data Searchers
  These three data search classes are responsible for performing actual data filtering based on the parsed command string.
  Each class receives a list of data objects and a query string, which is first passed through the tokenizer and parser.
  The command output is then interpreted to determine which fields (e.g., ID, name, content, category) should be checked.
  RegulationDataSearcher filters regulations by ID, name, content, or category, and supports both explicit field-based queries and free-text searches.
  UserDataSearcher handles user-related queries by matching against ID, name, and email.
  FeedbackSearcher processes id, content, userId, and regulationId fields, and follows a similar structure.
  Each searcher leverages the same tokenizer and parser, making our system highly maintainable and scalable.
  They also include fallback logic so that even a short query like “20006” or “James” can still produce meaningful results,
  ensuring robustness and usability across different search scenarios.

  Under Search Package:
  Code: [Class FeedbackSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/FeedbackSearcher.java?ref_type=heads)
  Code: [Class RegulationDataSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/RegulationDataSearcher.java?ref_type=heads)
  Code: [Class UserDataSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/UserDataSearcher.java?ref_type=heads)

- Searching Rules: <br>
    - Format: <br>

      search <collection> by <field> <value> [and/or <field> <value>] ... <br>
      <br>
    - Notes: <br>

      Use double or single quotes around multi-word values (e.g., "James Smith" or 'James Smith') <br>
      You can use 'and' or 'or' to combine multiple conditions. <br>
      <br>
    - Valid Collections ('s' is important): <br>
      users <br>
      regulation / regulations <br>
      feedback / feedbacks <br>
      <br>
    - Valid Fields: <br>
        - user: id, name, email <br>
        - regulation: id, name, content, category <br>
        - feedback: id, content, userid, regulationid <br>
          <br>
    - Examples Single Search ('AND' or 'OR')(Can be copied and pasted directly into the corresponding search for testing):
      1. search users by name James 
      2. search users by name "James Smith" and email user@example.com 
      3. search users by id 10002 or name James Williams 
      4. search regulations by category health 
      5. search regulations by name "rental" and content safety 
      6. search regulations by id 20008 or category "Ageing" 
      7. search feedbacks by content teachers 
      8. search feedbacks by userid 10095 and regulationid 20039 
      9. search feedbacks by content "public schools" or id 100002 <br>
         <br>
    - Examples Multi Search ('AND' and 'OR')(Can be copied and pasted directly into the corresponding search for testing): 
      1. search users by name james smith or name joshua davis and id 10000 <br>
      2. search users by email comp or email ad and id 10009 <br>
      3. search regulations by category health or id 20001 and name parental <br>
      4. search regulations by name remote and id 20005 or id 20025 <br>
      5. search feedbacks by id 10240 and id 102186 or id 100002 <br>
      6. search feedbacks by content accessible and id 100132 or id 100006 or userid 10279 <br>
         <br>
    - FIND COMMAND (Free-Text) <br>
      Format: 
      - find <terms> <br>
       
      Description: <br>
      - Performs a free-text search across all fields. <br>

      Examples: <br>
      - find Jennifer <br>
      - find James Smith <br>
      - find health <br>
      - find 100001 <br>
      - find 20009 <br>
        <br>
    - FALLBACK SHORTCUTS <br>
      Input: 
      - 20008 
      
      Interpreted as: <br>
      - search in user by id = '20008' <br>

      Input: <br>
      - James <br>
      
      Interpreted as: <br>
      - find entries containing 'James' in all fields <br>

      Input: <br>
      - James Williams <br>
      - Interpreted as: <br>
      - find entries containing 'james williams' in all fields <br>
      <br>
    - OTHER COMMANDS <br>
      - show all           => Show all records <br>
      - hi user            => Greeting detected <br>
      - hello admin        => Greeting detected <br>
<br>
<hr>

## Implemented Features

### Basic Features
1. [LogIn]. Description of feature: Users can log in based on the user email and password already existing in the firebase database. The login will be verified and automatically redirected to the administrator end and the user end. (easy)
   * Code: [Class LoginActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/LoginActivity.java?ref_type=heads) and [Class AuthService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/AuthService.java?ref_type=heads)
   * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

2. [DataFiles]. Description of feature: It can read local XML and JSON files and batch‐upload their contents to Firebase. On program startup, it then loads the data from Firebase into the local tree.
    * Code to the Data File [regulations.json](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/raw/regulations.json?ref_type=heads), [package assets](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/assets?ref_type=heads)
    * Link to the Firebase repo: [Firebase Console - digital-feedback-portal (Firestore data)](https://console.firebase.google.com/project/digital-feedback-portal/firestore/databases/-default-/data)

3. [LoadShowData]. Description of feature: Loads and syncs data from Firebase (and optional local XML/JSON imports) into an in-memory AVL-tree repository and exposes its sorted contents as LiveData so UI lists update automatically without manual refresh.
    * Code: [Class LocalData](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/LocalData.java?ref_type=heads) , [Class DaoRepository](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/repository/DaoRepository.java?ref_type=heads), and [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads)
    * Description of your implementation: Using a generic repository layer backed by an in-memory AVL tree that is initialized from Firebase on startup, supports batch imports from local XML/JSON via repo.add(...) (which also writes to Firestore), and then exposes the tree’s in-order list as a LiveData<List<T>>; Activities simply call observe(...) to automatically receive updates whenever data is added, deleted, or synced, so the RecyclerView stays in sync without any manual refresh calls.
4. [DataStream]. Description of feature: Provides a reactive LiveData stream of feedback items, posting updated lists whenever data is added or removed so any observing UI components refresh instantly.
     * Code: [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads)
    * Description of your implementation: A DataStream is implemented by exposing a `LiveData<List<FeedbackData1>>` via `FeedbackService.getFeedbackLiveData()`, and having both `addFeedback()` and `deleteFeedback()` call `feedbackLiveData.postValue(...)`, so that any UI-layer `observe()` callbacks are automatically triggered with the updated list to refresh the view.

5. [Search]. Description of feature: Allows users to input natural-language search commands (e.g. “search regulations id 123 and name ‘Act’”, “find water quality”, “show all”) which are parsed and executed against the app’s data collections.
    * Code: [Class Tokenizer](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Tokenizer.java?ref_type=heads), [Class Parser](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Parser.java?ref_type=heads), [Class Token](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/Token.java?ref_type=heads), [Class TokenType] (https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/parser/TokenType.java?ref_type=heads) ,and [Class AVLTree](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/util/AVLTree.java?ref_type=heads)
    * Description of your implementation: The login function is implemented in `LoginActivity` using two input fields for email and password, and a login button. When the button is clicked, `attemptLogin()` validates the inputs and calls `AuthService.login()` to perform authentication. If login is successful, user data (`userId`, `userName`, `isAdmin`) is saved in `SharedPreferences`, and the user is redirected to either the admin or user dashboard based on their role. Failed logins trigger an error message. The implementation ensures session persistence and separates UI, authentication, and navigation logic for clarity and maintainability.

6. [UXUI]. Description of feature: The app maintains a consistent design language across all screens, ensuring a smooth and visually cohesive user experience. It also gracefully handles orientation changes to preserve layout integrity in both portrait and landscape modes. The main colour schema we applied are: #3F51B5 (Deep blue for primary app elements), #2C3A8C (Darker variant for headers/buttons), #FFFFFF (White text/icons on primary background and screens), #000000 (Main text color), #666666 (Subdued color for secondary info). We applied bold text if anywhere is primary and needs to be highlighted for display. Also, we applied modular exhibition and list views to better regularised interface design, enables users to access and click on content more easily.
    * Code: [XML activity_add_regulation](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_add_regulation.xml?ref_type=heads),
      [XML activity_admin_dashboard](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_admin_dashboard.xml?ref_type=heads),
      [XML activity_admin_regulation_search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_admin_regulation_search.xml?ref_type=heads),
      [XML activity_chart_detail](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_chart_detail.xml?ref_type=heads),
      [XML activity_chat](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_chat.xml?ref_type=heads),
      [XML activity_edit_profile](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_edit_profile.xml?ref_type=heads),
      [XML activity_feedback_detail](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_feedback_detail.xml?ref_type=heads),
      [XML activity_feedback_search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_feedback_search.xml?ref_type=heads),
      [XML activity_my_feedback](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_my_feedback.xml?ref_type=heads),
      [XML activity_private_profile](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_private_profile.xml?ref_type=heads),
      [XML activity_regulation_detail](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_regulation_detail.xml?ref_type=heads),
      [XML activity_regulation_search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_regulation_search.xml?ref_type=heads),
      [XML activity_regulations](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_regulations.xml?ref_type=heads),
      [XML activity_search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_search.xml?ref_type=heads),
      [XML activity_user_dashboard](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_user_dashboard.xml?ref_type=heads),
      [XML activity_user_search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_user_search.xml?ref_type=heads),
      [XML admin_profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/admin_profile_activity.xml?ref_type=heads),
      [XML browse_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/browse_activity.xml?ref_type=heads),
      [XML item_admin_regulation](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_admin_regulation.xml?ref_type=heads),
      [XML item_chat_message](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_chat_message.xml?ref_type=heads),
      [XML item_chat_message_ai](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_chat_message_ai.xml?ref_type=heads),
      [XML item_comment](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_comment.xml?ref_type=heads),
      [XML item_feedback](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_feedback.xml?ref_type=heads),
      [XML item_regulation](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_regulation.xml?ref_type=heads),
      [XML item_user](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/item_user.xml?ref_type=heads),
      [XML list_item](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/list_item.xml?ref_type=heads),
      [XML login_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/login_activity.xml?ref_type=heads),
      [XML profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/profile_activity.xml?ref_type=heads).
    * Description of your implementation:  The design language is applied across all major activities such as LoginActivity, UserProfileActivity, AdminDashboardActivity, and ChartDetailActivity... using shared color resources, in-class colour embeddings and consistent layout patterns defined in res/values/colors.xml and styles.xml. For our typography and elements, Fonts, paddings, margins, and drawable styles are standardized using styles.xml and reused across layouts.
      Icons like the back arrow and pen/paper logo follow the same design proportions and color themes. For our orientation support: All activities use ConstraintLayout or LinearLayout with layout_width="match_parent" and layout_height="wrap_content" or 0dp + constraints to allow responsive resizing. Where needed, separate layout folders like layout-land are defined for landscape orientation. Also, we applied grid and list view layout structure for dashboard (For modular design to categorised to different areas) and searching interface thoroughly for the app.
      The reason we are having this design is a uniform design enhances usability and visual appeal, making our app more intuitive for users—including elderly users targeted by the app’s public service function and other general users. Color choices reflect a formal and trustworthy government aesthetic (#3F51B5 is commonly used in institutional apps based on our research), and the layout responsiveness ensures accessibility across different device orientations and screen sizes.

7. [UIFeedback]. Description of feature: The UI provides clear and informative feedback to users after interactions such as form submissions, login attempts, or data searches. This includes both success confirmations and contextual error messages to guide users in resolving issues effectively.
    * Code: [Class LoginActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/LoginActivity.java?ref_type=heads),
      [Class UserSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/UserSearchActivity.java?ref_type=heads),
      [Class FeedbackSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/FeedbackSearchActivity.java?ref_type=heads),
      [Class AddRegulationActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AddRegulationActivity.java?ref_type=heads),
      [Class AdminRegulationSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AdminRegulationSearchActivity.java?ref_type=heads),
      [Class Admin_Profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Admin_Profile_activity.java?ref_type=heads),
      [Class ChartDetailActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/ChartDetailActivity.java?ref_type=heads),
      [Class ChatActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/ChatActivity.java?ref_type=heads),
      [Class EditProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/EditProfileActivity.java?ref_type=heads),
      [Class MyFeedback_Activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/MyFeedback_Activity.java?ref_type=heads),
      [Class PrivateProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/PrivateProfileActivity.java?ref_type=heads),
      [Class RegulationSearchActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/RegulationSearchActivity.java?ref_type=heads),
      [Class Search](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Search_Activity.java?ref_type=heads),
      [Class UserDashboardActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/UserDashboardActivity.java?ref_type=heads),
      [Class AuthService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/AuthService.java?ref_type=heads),
      [Class CategoryService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/CategoryService.java?ref_type=heads),
      [Class CommentService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/CommentService.java?ref_type=heads),
      [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads),
      [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads),
      [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads),
    * Description of your implementation:The feedback function is implemented firstly through Toasts and Snackbars: providing immediate, unobtrusive feedback using Android’s Toast or Snackbar. For example, if a user enters invalid login credentials, they receive a toast: "Invalid email or password. Please try again." Also, input field errors prompt is implemented: Fields like email, password, and search inputs use setError() to display inline validation messages, such as "Email format is incorrect" or "Search input cannot be empty."
      Failure Callbacks is implemented, in services like UserService and FeedbackService, error handling is implemented in OnFailureListener, which displays user-friendly error messages (e.g., "Loading data from Firebase". "Failed to load data.").
      The reason we are having this design is by providing immediate and context-aware feedback, user frustration can be reduced, especially for less tech-savvy users. Also, error messages and guidance help users understand what went wrong and how to fix it, improving task completion rates and trust in the app. At last, UI feedback with error prompting are particularly critical in a government-facing application where clarity, reliability, and accessibility are expected, especially by older or first-time users.
   <br>

### Custom Features
Feature Category: Greater Data Usage, Handling and Sophistication <br>
1. [Data-Graphical]. The data visualization interface provides a graphical summary of user feedback activity categorized by regulation in admins' dashboard and an individual page. Using a horizontal bar charts layout, connected to the firebase, users (admins) can view aggregated counts of feedback submissions per regulation or category in real time. Each bar represents one regulation or topic, with its length proportional to the number of feedback items associated with it. Press 'I' or 'O' key on keyboard allows users to zoom in and zoom out for information, offering an interactive exploration of feedback trends. This visualization helps identify which regulations are generating the most public response and also checking the changes of counts intuitively when feedback are sent. (hard).
   * Code: [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads) and [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads) and [Class ChartDetailActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/ChartDetailActivity.java?ref_type=heads) and [AdminDashboardActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/AdminDashboardActivity.java?ref_type=heads) and [XML activity_chart_detail](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_chart_detail.xml?ref_type=heads)
   and [XML activity_admin_dashboard](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/res/layout/activity_admin_dashboard.xml?ref_type=heads)
   * Description of your implementation: The data graphical report feature is implemented using MPAndroidChart in the ChartDetailActivity, populated with data via FeedbackService and RegulationService. After collecting feedback records, the app groups them by regulation ID or category and counts the number of occurrences from database. These counts are then passed to a BarDataSet and rendered inside a HorizontalBarChart. User interaction is handled through chart listeners with keys to provide zooming behaviour on bar tap. This feature enhances user insight by transforming useful raw data in the app into visual analytics, enabling better administrative decision-making and engagement tracking with high interactivity.

   <br><br>

Feature Category: Greater Data Usage, Handling and Sophistication <br>
2. [Data-Profile]. Each user has a dedicated "My Profile" page displaying their name, ID, email, phone number, and introduction. Users can update selected fields (like phone and bio) through an edit interface. A system-generated profile picture is assigned based on the user ID and cannot be changed. The profile also includes a toggle to set visibility to public or private.(easy)
    * Code: [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads) and [Class Profile_activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/Profile_activity.java?ref_type=heads)
    * Description of your implementation: User profile data is managed through UserService, which provides getUserProfile(), findUserById(), and updateUser() to interact with Firestore. The Profile_activity loads profile data from Firestore and displays fields such as name, email, phone, and introduction. Editable fields can be changed through a dedicated edit interface and saved using updateUser(). Profile privacy is handled using setUserPrivacy(), which updates the profile_is_private field in Firestore. A system-generated avatar is mapped from user ID and shown in a fixed layout, ensuring it cannot be edited by users.

   <br><br>

Feature Category: Greater Data Usage, Handling and Sophistication <br>
3. [Data-Deletion] Deletion functionality is implemented for both admin and user roles. Admin users can delete regulations directly from the admin interface using AVL tree operations to maintain consistency. Regular users can delete their own feedback items from their profile or feedback list. (medium)
    * Code: [Class RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/RegulationService.java?ref_type=heads), [Class FeedbackService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/FeedbackService.java?ref_type=heads), and [Class AVLTree](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/util/AVLTree.java?ref_type=heads)
    * Description of your implementation:Deletion is implemented via service-layer methods that update both local AVL trees and Firestore. In the admin panel, RegulationService.deleteRegulation() is used to remove a regulation from both memory and persistent storage. In the user interface, feedback items can be deleted through FeedbackService.deleteFeedback(), which synchronizes deletions to Firestore and removes the entry from the local in-order list. This ensures that user and admin deletions are consistent and efficient across app sessions.
   
   <br><br>

Feature Category: User Interactivity <br>
4. [Interact-Micro] Users can like feedback and comments. The liked state and like count are stored in SharedPreferences, enabling real-time UI updates. However, since the data is only stored locally, likes are not preserved across sessions or different devices. (easy)
   * Code: [Class FeedbackAdapter](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/adapter/FeedbackAdapter.java?ref_type=heads)
   * Description of your implementation: The like system is implemented entirely client-side for both feedback and comment objects. In FeedbackAdapter, each item’s like state is stored using SharedPreferences with a key prefix system (liked_{id} and count_{id}). When a like button is tapped, the new state and count are saved locally and reflected immediately in the UI. The data is not uploaded to Firestore, so likes are reset on logout or reinstall. This design provides immediate responsiveness but intentionally limits persistence for simplicity.
   
   <br><br>

Feature Category: Privacy <br>
5. [Privacy-Visibility] Users can toggle their profile visibility using a switch on their profile page. If set to private, the user's feedback and comments become invisible to other users but remain accessible to admin users. Attempts to view private profiles redirect to a separate "Private Profile" screen. (easy)
   * Code: [Class PrivateProfileActivity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/view/activity/PrivateProfileActivity.java?ref_type=heads), and [Class UserService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/service/UserService.java?ref_type=heads)
   * Description of your implementation: User privacy is toggled via a switch in Profile_activity, calling UserService.setUserPrivacy() to update a boolean field in Firestore. When another user attempts to view a profile, the app checks the isProfileIsPrivate flag via getUserProfile(). If the profile is private, the user is redirected to PrivateProfileActivity which displays a restricted access notice. Admins, however, can bypass this restriction via UserService.getUserProfile() to ensure full moderation access. This logic maintains a balance between user control and administrative oversight.

   <br><br>
<hr>

### Surprise Feature

1. Modularity and Replaceability <br>
The team implemented modularity and replaceability for the LLM module using the factory pattern. The `ILLMClient` interface abstracts LLM interaction behavior, while `LLMClientFactory` creates instances, currently returning `GeminiClient`. This design conceals implementation details, enabling seamless switching to other LLM services (e.g., `HuggingFaceClient`) by adding new client classes without altering core logic. This approach enhances code flexibility and maintainability, meeting the client’s replaceability needs.

2. Software License Selection <br>
The team selected the MIT License for its simplicity and permissiveness, ideal for integrating third-party LLM services (e.g., Gemini API) and handling public data. MIT permits free use, modification, and distribution with only a copyright notice, aligning with the openness of free Hugging Face models.  
In our Gov App, public data (e.g., regulations) is processed via LLM outputs, and MIT supports public service use without mandating open-sourcing modifications, fitting government transparency goals. Third-party terms (e.g., API key confidentiality) are respected, as MIT’s flexibility accommodates compliance while allowing distribution. Unlike GPL, MIT avoids forcing open-source dependencies; compared to Apache, it’s simpler, reducing legal complexity. Thus, MIT balances openness, compliance, and project needs effectively.

3. Ethical Considerations <br>
A key ethical concern with LLM use is generating inaccurate or biased responses, potentially misleading users. Per IEEE Ethics (Principle 1: Public Interest), technologists must ensure systems don’t harm the public. Our Gov App uses the Gemini API, where outputs may reflect training data biases, risking incorrect advice (e.g., regulation misinterpretation). We mitigate this by providing context via system prompts, though full model control is impossible. We recommend adding a UI disclaimer urging users to verify critical information and suggest future human review mechanisms to prioritize public interest.


<br> <hr>


## Testing Summary
### UnitTest
![img.png](img.png)

1. Tests for Search
   - Code: [FeedbackSearcherTest.java, RegulationSearcherTest.java, UserSearcherTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/test/java/com/example/myapp/unitTest/FeedbackSearcherTest) for the [FeedbackSearcher Class, RegulationSearcher, UserSearcher](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/search/FeedbackSearcher.java)
   - * Number of test cases: FeedbackSearcherTest: 17, RegulationSearcherTest: 13, UserSearcherTest: 14 *
   - * Code coverage: Classes: 100 % (3/3), Methods: 100 % (18/18), Lines: 93 %, Branches: 80 % *
   - * Types of tests created and descriptions:
     1. Field-based queries: search by ID, by userID, by regulationID, etc.
     2. Full-text fallback:when field lookup fails, fall back to text search. 
     3. Logical operators:AND/OR combinations across fields. 
     4. Edge cases:empty queries, null inputs, no-match behavior.*

2. Tests for AVLTree
    - Code: [AVLTreeTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/test/java/com/example/myapp/unitTest/AVLTreeTest.java) for the [AVLTree class](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/main/java/com/example/myapp/util/AVLTree.java)
    - * Number of test cases: 4, testEmptyTree, testInsertAndSearchAllTypes, testInOrderTraversalAllTypes ,testDeleteVariousTypes*
    - * Code coverage: Classes: 100 % (2/2), Methods: 100 % (17/17), Lines: 87 %(88/101), Branches: 64 %(45/70)*
    - * Types of tests created and descriptions:
      1. Insertion & Search: inserting various DataItem subclasses and searching by ID.
      2. In-order Traversal: inOrder() returns items sorted by ID.
      3. Deletion: removing nodes updates tree size and traversal.
      4. Duplicate Handling: reinserting the same ID does not increase size.*

3. Tests for Parser
    - Code: [ParserTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/test/java/com/example/myapp/unitTest/ParserTest.java) for the [Parser, Token, Tokenizer class](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/parser)
    - * Number of test cases: 18, Covers Tokenizer scenarios (greetings, quoted values, case‐insensitive splitting) and Parser scenarios (GREET, SHOW ALL, single‐field/multi‐field searches, AND/OR logic, fallback behavior, invalid inputs).*
    - * Code coverage: Classes: 100 % (4/4), Methods: 87 % (7/8), Lines: 97 % (147/151), Branches: 87 % (115/132)*
    - * Types of tests created and descriptions:
      1. Tokenizer Tests: tokenization of keywords, singular/plural normalization, quoted strings.
      2. Parser Tests: parsing GREET, SHOW ALL, field-based clauses, logical combinations, and fallback modes.*

4. Tests for Service Layer
    - Code: [AuthServiceTest.java, CategoryServiceTest.java, CommentServiceTest.java, FeedbackServiceTest.java, RegulationServiceTest.java, UserServiceTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/test/java/com/example/myapp/unitTest/ServiceLayerTest) for the [ALl the Service Class](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/service)
    - * Number of test cases: 34*
    - * Code coverage: Classes: Classes: 100 % (8/8), Methods: 84 % (38/45), Lines: 85 % (123/144), Branches: 87 % (43/50)*
    - * Types of tests created and descriptions:
      1. Login success (admin vs. non-admin), no matches, failure callback
      2. getAllCategories() returns all categories in sorted order
      3. getAllComments(), getCommentById(), addComment()
      4. Local CRUD, user-filtered queries, LiveData notifications, listener management
      5. CRUD, category filtering, combined field/text searches
      6. Delegation of add/find/update/delete, privacy flag, bulk fetch*

### Integration Test
Our integration tests focus exclusively on the Service layer—because in our MVC design the UI calls Service, Service calls Repository, and Repository synchronously updates both the in-memory AVL tree and the Firestore backend. By driving each Service method end-to-end (e.g. FeedbackService.add/update/deleteFeedback), we automatically verify local cache behavior, remote persistence, and asynchronous callbacks in one shot. For example, our FeedbackServiceIntegrationTest snapshots the feedbacks collection, calls addFeedback(), awaits the Firestore write, asserts the new document, then exercises update and delete in the same fashion—proving that the full stack (Service → Repository → Tree + Firestore) works correctly.
![img_1.png](img_1.png)

Code: [AuthServiceIntegrationTest.java, CategoryServiceIntegrationTest.java, CommentServiceIntegrationTest.java, FeedbackServiceIntegrationTest.java, RegulationServiceIntegrationTest.java, UserServiceIntegrationTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/androidTest/java/com/example/myapp/integrationTest?ref_type=heads)

Classes Under Test: [AuthService, CommentService, CategoryService, FeedbackService, RegulationService](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/main/java/com/example/myapp/service)

Types of tests and descriptions:

1. AuthService: full login flow against a real Firestore collection, including admin flag and callback verification.

2. CategoryService: end-to-end retrieval of all categories with Firestore backup/restore for repeatability.

3. CommentService: integration of addComment(), getAllComments(), and getCommentById() against Firestore and local tree.

4. FeedbackService: complete CRUD cycle—add, retrieve, update, delete—syncing Firestore writes with in-memory tree.

5. RegulationService: end-to-end add/update/delete on Firestore-backed data and in-memory tree, plus query verification.

6. UserService: asynchronous add/find/update/delete operations with callback coordination via latches.



### UITest
![UItestCoverageReport.png](UItestCoverageReport.png)
1. Tests for Login & Dashboards
    - Code [LoginActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/LoginActivityTest.java?ref_type=heads),[AdminDashboardActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/AdminDashboardActivityTest.java?ref_type=heads) ,[UserDashboardActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/UserDashboardActivityTest.java?ref_type=heads)
    - * Number of test cases: LoginActivityTest: 5, AdminDashboardActivityTest: 8, UserDashboardActivityTest: 7
    - * Code coverage:Classes: 100 % (3/3), Methods: 93 % (28/30), Lines: 88 % , Branches: 70 %
    - * Test types & descriptions:
        1. Authentication flows: valid/invalid credentials, error messages.
        2. Permission gating: admin vs. regular user dashboards.
        3. Navigation cards: tapping Profile, Feedback, Regulations, Search, Chat navigates correctly.
        4. UI element visibility: ensures status texts and buttons appear as expected.

2. Tests for Search & Filtering UI
    - Code [SearchActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/SearchActivityTest.java?ref_type=heads), [AdminRegulationSearchActivityTest.java](), [FeedbackSearchActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/FeedbackSearchActivityTest.java?ref_type=heads), [RegulationsActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/RegulationsActivityTest.java?ref_type=heads), [BrowseActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/BrowseActivityTest.java?ref_type=heads)
    - * Number of test cases:SearchActivityTest: 8, AdminRegulationSearchActivityTest: 7, FeedbackSearchActivityTest: 6, RegulationsActivityTest: 5, BrowseActivityTest: 4
    - * Code coverage:Classes: 100 % (5/5), Methods: 90 % (36/40), Lines: 85 %, Branches: 65 %
    - * Test types & descriptions:
        1. Text input filtering: typing a query updates RecyclerView.
        2. Clear functionality: clear-button resets input and list.
        3. Chip filters: selecting/unselecting category chips applies correct filters.
        4. Edge cases: empty query, no-match displays hint.
        5. Item clicks: tapping a regulation opens detail screen.

3. Tests for Detail & Edit Screens
    - Code: [RegulationDetailActivityTest.java](), [FeedbackDetailActivityTest.java](), [ProfileActivityTest.java](), [EditProfileActivityTest.java](), [PrivateProfileActivityTest.java](),[ChartDetailActivityTest.java]()
    - * Number of test cases: RegulationDetail: 6, FeedbackDetail: 6, ProfileActivity: 4, EditProfile: 5, PrivateProfile: 3, ChartDetail: 4
    - * Code coverage: Classes: 100 % (6/6) Methods: 94 % (47/50) Lines: 90 % Branches: 75 %
    - * Test types & descriptions
        1. Data binding: Intent extras display correctly in TextViews.
        2. Submit actions: submitting feedback/comment shows progress and updates list.
        3. Toolbar navigation: Up-button finishes activity.
        4. Gesture handling: single/double-tap zoom in/out on charts.
        5. Privacy toggle: switching profile privacy persists and shows toast.

4. Tests for Chat & My-Feedback Screens
    - Code [ChatActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/ChatActivityTest.java?ref_type=heads), [MyFeedbackActivityTest.java](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/blob/main/src/app/src/androidTest/java/com/example/myapp/view/activity/MyFeedbackActivityTest.java?ref_type=heads)
    - * Number of test cases: ChatActivityTest: 10, MyFeedbackActivityTest: 5
    - * Code coverage: Classes: 100 % (2/2), Methods: 88 % (23/26), Lines: 89 %, Branches: 60 %
    - * Test types & descriptions:
        1. Message send/receive: typing and sending messages updates RecyclerView.
        2. Auto-scroll: new messages scroll into view.
        3. LiveData observation: MyFeedback list shows only current user’s entries.
        4. Empty state: no-feedback displays placeholder.


<br> <hr>




## Summary of Known Errors and Bugs

*[Where are the known errors and bugs? What consequences might they lead to?]*
*List all the known errors and bugs here. If we find bugs/errors that your team does not know of, it shows that your testing is not thorough.*

1. *Bug 1:*
    - In our current Espresso UI tests, we’re using fake services by adding mock implementations in the 
   androidTest source set that override the real ones. 
    - To make the override work, the fake classes must have exactly the same names, but this would then break the integration tests also 
   located in androidTest. 
    - In order to run the integration tests, we have to delete the[package service](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/androidTest/java/com/example/myapp/service?ref_type=heads)
   and the [package activity](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/androidTest/java/com/example/myapp/view/activity?ref_type=heads) from the androidTest folder. To run the Espresso UI tests we must remove [package integrationTest](https://gitlab.cecs.anu.edu.au/u7985777/gp-25s1/-/tree/main/src/app/src/androidTest/java/com/example/myapp/integrationTest?ref_type=heads). This bug was caused by team members not understanding the overlap in responsibilities when dividing up the work, which led to these dependency conflicts.

2. *Bug 2:*
    - When searching for regulations, we can only enter your search text first and then apply filters — or use one or the other on its own. we cannot apply a filter first and then enter your search text.
    - If an extremely complex search occur, for example, a search sequence contains 2 'AND' and 2 'OR' logic or even more would lead to no search outcome. This means there are still improvements space available for our parser and tokenizer design apart from basic search.

3. *Bug 3:*
    - When user is being searched, sometimes the profile image might be changing, happens only with a single outcome search (e.g. Search only James Smith, James Smith's profile image might be changing to another one). 
   It will not lead to any serious consequences (All the profile images presented well), only impacting on aesthetics.
<br> <hr>


## Team Management

### Meeting Minutes
- *[Team Meeting 1](meeting-11-04.md)*
  <br>Each team member briefly reports their idea, raises any roadblocks, and identifies any assistance they need.

    The meeting facilitator records key issues and decisions, ensuring the meeting ends on time.
- *[Team Meeting 2](meeting-20-04.md)*
  <br>Confirm software development idea in detail based on Git discussions and last meeting’s results; plan functions and target user groups.

    Carry out functional division of labor and build project framework, basic programming, and temporary data production.

    Confirm project progress and goals for the next stage.
- *[Team Meeting 3](meeting-25-04.md)*
  <br>Brief recap of last meeting’s action items and review of Git issues/PRs.

    Discuss potential features from Git proposals, recent research, and previous outcomes; finalize scope and success criteria.

    Define deliverables, priorities, and deadlines for the upcoming sprint.
- *[Team Meeting 4](meeting-02-05.md)*
  <br>Each team member shares progress and technical blockers.

    Discuss current technical challenges and identify solutions.

    Define development direction for the next stage and assign tasks.
- *[Team Meeting 5](meeting-05-05.md)*
  <br>Rapid code walkthrough to identify refactoring and optimization opportunities.

    Focused discussion on feature set; clarify incomplete tasks.

    Draft design/specification document capturing all decisions.

    Assemble materials for Checkpoint 2: progress summaries and demo artifacts.
<hr>

### Conflict Resolution Protocol

1. Purpose & Scope<br>
This protocol defines a standardized process for our 6–8-week project team to identify, discuss, and resolve conflicts, ensuring:
- Rapid consensus
- Minimized project risk
- Clear contingency plans for unforeseen events (illness, delays, communication breakdowns, etc.)

2. Communication Channels & Frequency
2.1 Primary Channels
- **Instant Messaging:** WeChat
- **Email:** Archive all key decisions and documents
- **Weekly Sync:** 1× per week to review progress and assign tasks
2.2 Response Expectations
- **Instant Messages:** within 30 minutes
- **Emails:** within 2 hours
- **Emergencies:** phone or voice call immediately

3. Conflict Identification & Reporting
   Any member noticing one of the following must @everyone in the team chat immediately:
    - Task overdue
    - Critical dependency at risk
    - Severe disagreement on requirements or implementation
    - Member unresponsive for 1 hour

4. Decision & Consensus Process<br>
   4.1 **Gather Information**
    - Who, when, what happened
    - Impact on milestones, quality, risk

   4.2 **Team Discussion** (≤ 30 minutes)
    - Each stakeholder speaks (≤ 3 minutes each)
    - Meetings scriber records key points

   4.3 **Generate Options**
    - List ≥ 2 feasible solutions
    - Compare pros, cons, and schedule impact

   4.4 **Vote & Decide**
    - **Unanimous:** 100 % agree → implement
    - **Otherwise:** simple majority (≥ 60 %)

   4.5 **Execute & Track**
    - Assign owner and deadline
    - Report status at next weekly sync

5. Typical Contingency Scenarios

| Scenario                                         | Resolution                                                                                                      |
|--------------------------------------------------|-----------------------------------------------------------------------------------------------------------------|
| **1. Member sick in final week**                 | - Conduct team discussion immediately and reassign tasks among team reasonably                                  |
| **2. Task incomplete 48 h before checkpoint**    | - Team reminds 48 h before check point<br>- If still pending, other members “take over” the remaining work      |
| **3. Member unresponsive for ≥ half day**        | - Attempt phone/text contact<br>- If no reply within 24 h, redistribute their tasks; announce in weekly meeting |
| **4. Different interpretations of requirements** | - Hold Meeting for Requirements Clarification <br>- Update our app requirements                                 |

6. Risk Mitigation & Contingency Plans
- **Buffer Time:** 1–2 days before each milestone for unexpected delays
- **Documentation:** Keep code, designs, tests up-to-date in shared repo

7. Retrospective & Continuous Improvement<br>
   After project completion, the team will:<br>
   7.1 Review all conflict events and outcomes<br>
   7.2 Document lessons learned

