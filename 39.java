import java.util.*;

public class RealTimeTranslationService {
    private Map<String, LanguageModel> languageModels;
    private SpeechRecognizer speechRecognizer;
    private TextTranslator textTranslator;

    public RealTimeTranslationService() {
        languageModels = new HashMap<>();
        speechRecognizer = new SpeechRecognizer();
        textTranslator = new TextTranslator();
    }

    public void addLanguageModel(String language, LanguageModel model) {
        languageModels.put(language, model);
    }

    public void recognizeSpeech(String audio) {
        speechRecognizer.recognize(audio);
    }

    public void translateText(String text, String sourceLanguage, String targetLanguage) {
        textTranslator.translate(text, sourceLanguage, targetLanguage);
    }
}
import java.util.*;

public class LanguageModel {
    private String language;
    private Map<String, String> translations;

    public LanguageModel(String language) {
        this.language = language;
        translations = new HashMap<>();
    }

    public String getLanguage() {
        return language;
    }

    public Map<String, String> getTranslations() {
        return translations;
    }
}
import java.util.*;

public class WrittenLanguageProcessor {
    private RealTimeTranslationService translationService;

    public WrittenLanguageProcessor(RealTimeTranslationService translationService) {
        this.translationService = translationService;
    }

    public void processText(String text, String sourceLanguage, String targetLanguage) {
        translationService.translateText(text, sourceLanguage, targetLanguage);
    }
}
import java.util.*;

public class MultiLanguageSupport {
    private RealTimeTranslationService translationService;

    public MultiLanguageSupport(RealTimeTranslationService translationService) {
        this.translationService = translationService;
    }

    public void supportMultipleLanguages(String text, String sourceLanguage, String targetLanguage) {
        translationService.translateText(text, sourceLanguage, targetLanguage);
    }
}
import java.util.*;

public class VoiceFormatSupport {
    private RealTimeTranslationService translationService;

    public VoiceFormatSupport(RealTimeTranslationService translationService) {
        this.translationService = translationService;
    }

    public void supportVoiceFormat(String audio) {
        translationService.recognizeSpeech(audio);
    }
}