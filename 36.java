    import java.util.*;

public class AugmentedRealitySystem {
    private Map<String, EducationalContent> educationalContent;
    private ARDisplay arDisplay;
    private UserInput userInput;

    public AugmentedRealitySystem() {
        educationalContent = new HashMap<>();
        arDisplay = new ARDisplay();
        userInput = new UserInput();
    }

    public void addEducationalContent(String id, EducationalContent content) {
        educationalContent.put(id, content);
    }

    public void displayEducationalContent(String id) {
        EducationalContent content = educationalContent.get(id);
        arDisplay.display(content);
    }

    public void handleUserInput() {
        userInput.handleInput();
    }
}
  
import java.util.*;

public class EducationalContent {
    private String id;
    private String type;
    private String[] media;

    public EducationalContent(String id, String type, String[] media) {
        this.id = id;
        this.type = type;
        this.media = media;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String[] getMedia() {
        return media;
    }
}
   
import java.util.*;

public class ARDisplay {
    public void display(EducationalContent content) {
        // Implement logic to display educational content
    }
}
   
import java.util.*;

public class UserInput {
    public void handleInput() {
        // Implement logic to handle user input
    }
}

import java.util.*;

public class ScienceEducation {
    private AugmentedRealitySystem arSystem;

    public ScienceEducation(AugmentedRealitySystem arSystem) {
        this.arSystem = arSystem;
    }

    public void addEducationalContent(String id, EducationalContent content) {
        arSystem.addEducationalContent(id, content);
    }

    public void displayEducationalContent(String id) {
        arSystem.displayEducationalContent(id);
    }
}
   
import java.util.*;

public class HistoryEducation {
    private AugmentedRealitySystem arSystem;

    public HistoryEducation(AugmentedRealitySystem arSystem) {
        this.arSystem = arSystem;
    }

    public void addEducationalContent(String id, EducationalContent content) {
        arSystem.addEducationalContent(id, content);
    }

    public void displayEducationalContent(String id) {
        arSystem.displayEducationalContent(id);
    }
}
   
import java.util.*;

public class Interactive3DModel {
    private String id;
    private String type;
    private String[] media;

    public Interactive3DModel(String id, String type, String[] media) {
        this.id = id;
        this.type = type;
        this.media = media;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String[] getMedia() {
        return media;
    }
}
  
import java.util.*;

public class MultimediaContent {
    private String id;
    private String type;
    private String[] media;

    public MultimediaContent(String id, String type, String[] media) {
        this.id = id;
        this.type = type;
        this.media = media;
    }

    public String getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String[] getMedia() {
        return media;
    }
}