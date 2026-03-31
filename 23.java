import java.util.*;

public class CollaborativeDocumentEditor {
    private Map<String, Document> documents;
    private Map<String, User> users;

    public CollaborativeDocumentEditor() {
        documents = new HashMap<>();
        users = new HashMap<>();
    }

    public void createDocument(String documentId, String content) {
        Document document = new Document(documentId, content);
        documents.put(documentId, document);
    }

    public void addUser(String userId, String username) {
        User user = new User(userId, username);
        users.put(userId, user);
    }

    public void addComment(String documentId, String userId, String comment) {
        Document document = documents.get(documentId);
        User user = users.get(userId);
        document.addComment(user, comment);
    }

    public void editDocument(String documentId, String userId, String newContent) {
        Document document = documents.get(documentId);
        User user = users.get(userId);
        document.editContent(user, newContent);
    }

    public String getDocumentContent(String documentId) {
        Document document = documents.get(documentId);
        return document.getContent();
    }

    public List<Comment> getComments(String documentId) {
        Document document = documents.get(documentId);
        return document.getComments();
    }

    private class Document {
        private String id;
        private String content;
        private List<Comment> comments;

        public Document(String id, String content) {
            this.id = id;
            this.content = content;
            comments = new ArrayList<>();
        }

        public void addComment(User user, String comment) {
            comments.add(new Comment(user, comment));
        }

        public void editContent(User user, String newContent) {
            // Implement conflict resolution algorithm here
            content = newContent;
        }

        public String getContent() {
            return content;
        }

        public List<Comment> getComments() {
            return comments;
        }
    }

    private class User {
        private String id;
        private String username;

        public User(String id, String username) {
            this.id = id;
            this.username = username;
        }
    }

    private class Comment {
        private User user;
        private String comment;

        public Comment(User user, String comment) {
            this.user = user;
            this.comment = comment;
        }
    }
}
import java.util.*;

public class RealTimeSynchronization {
    private Map<String, Document> documents;
    private Map<String, User> users;

    public RealTimeSynchronization() {
        documents = new HashMap<>();
        users = new HashMap<>();
    }

    public void synchronizeDocument(String documentId, String userId, String newContent) {
        Document document = documents.get(documentId);
        User user = users.get(userId);
        document.synchronizeContent(user, newContent);
    }

    private class Document {
        private String id;
        private String content;
        private List<Comment> comments;
        private Map<String, String> userChanges;

        public Document(String id, String content) {
            this.id = id;
            this.content = content;
            comments = new ArrayList<>();
            userChanges = new HashMap<>();
        }

        public void synchronizeContent(User user, String newContent) {
            // Implement real-time synchronization algorithm here
            userChanges.put(user.getId(), newContent);
            content = mergeChanges(userChanges);
        }

        private String mergeChanges(Map<String, String> userChanges) {
            // Implement conflict resolution algorithm here
            return "";
        }
    }
}