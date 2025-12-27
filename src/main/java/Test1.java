import java.io.InputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.util.*;

//Apache OpenNLP
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.Span;
import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.TokenNameFinder;
import opennlp.tools.namefind.TokenNameFinderModel;

//Stanford NLP
import edu.stanford.nlp.ling.HasWord;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.process.CoreLabelTokenFactory;
import edu.stanford.nlp.process.DocumentPreprocessor;
import edu.stanford.nlp.process.PTBTokenizer;

//Lingpipe
import com.aliasi.tokenizer.IndoEuropeanTokenizerFactory;
import com.aliasi.tokenizer.LowerCaseTokenizerFactory;
import com.aliasi.tokenizer.EnglishStopTokenizerFactory;
import com.aliasi.tokenizer.PorterStemmerTokenizerFactory;
import com.aliasi.tokenizer.TokenizerFactory;

public class Test1 {
    private static final String TOKEN_MODEL = "/models/en-token.bin";
    private static final String PERSON_MODEL = "/models/en-ner-person.bin";

    public static void main(String[] args) throws Exception {
        //OpenNLP-токенизация
        String sentence2 = "Welcome to the Apache OpenNLP! The Apache OpenNLP library provides binary models for processing of natural language text. This repository is intended for the distribution of model files as a Maven artifacts.\n";
        String sentence1 = "Добро пожаловать в OpenNLP! Её можно использовать с разными языками. Как- будто бы IDEA - инструмент для работы с NLP.\n";
        System.out.println();
        try (InputStream modelIn = Test1.class.getResourceAsStream("/models/opennlp-ru-ud-gsd-tokens-1.3-2.5.4.bin")) {
            TokenizerModel model = new TokenizerModel(modelIn);
            TokenizerME tokenizer = new TokenizerME(model);

            //String sentence = "Welcome to the Apache OpenNLP! The Apache OpenNLP library provides binary models for processing of natural language text. This repository is intended for the distribution of model files as a Maven artifacts.\n";
            String sentence = "Добро пожаловать в OpenNLP! Её можно использовать с разными языками. Как- будто бы IDEA - инструмент для работы с NLP.\n";
            String[] tokens = tokenizer.tokenize(sentence);

            System.out.println("Результат разбиения предложений на токены при помощи OpenNLP:\n");
            for (String token : tokens) {
                System.out.println(token);
            }
        }

        System.out.println("\nТокенизация при помощи Lingpipe:");
        lingpipeExamples();


        //Поиск имён в тексте при помощи OpenNLP

        System.out.println("\nПоиск имён в тексте при помощи OpenNLP:");
        Tokenizer tokenizer1 = loadTokenizer();
        NameFinderME nameFinder = loadNameFinder();

        String sentence5 = "Welcome to the Apache OpenNLP, John Doe! The Apache OpenNLP library provides binary models for processing of natural language text for Bobby Hull. This repository from Alexander Ovechkin is intended for the distribution of model files as a Maven artifacts.\n";
        String sentence6 = "Добро пожаловать в OpenNLP, Иван Иванов! Её можно использовать с разными языками даже для Николая Валуева. Как- будто бы IDEA, которую не разрабатывал Павел Дуров, - инструмент для работы с NLP.\n";
        System.out.println();

        String[] tokens1 = tokenizer1.tokenize(sentence5);

        Span[] persons = nameFinder.find(tokens1);

        System.out.println("Найденные имена: ");
        for (Span person : persons) {
            String name = String.join(" ", Arrays.copyOfRange(tokens1, person.getStart(), person.getEnd()));
            System.out.printf("Имя: '%s' (в позициях %d - %d)%n", name, person.getStart(), person.getEnd());
        }

        nameFinder.clearAdaptiveData();

        //Stanford NLP-токенизация
        System.out.println("\nРезультат разбиения предложений на токены при помощи Stanford NLP:\n");
        PTBTokenizer ptb = new PTBTokenizer(
                new StringReader(sentence1), new CoreLabelTokenFactory(), null);
        while (ptb.hasNext()) {
            System.out.println(ptb.next());
        }

        //Определение границ предложений
        System.out.println("\n");
        System.out.println("Разбивка текста на предложения при помощи DocumentPreprocessor библиотеки Stanford NLP:\n");
        Reader reader = new StringReader(sentence1);
        DocumentPreprocessor documentPreprocessor = new DocumentPreprocessor(reader);
        List<String> sentenceList = new LinkedList<String>();
        for (List<HasWord> element : documentPreprocessor) {
            StringBuilder sentence = new StringBuilder();
            List<HasWord> hasWordList = element;
            for (HasWord token : hasWordList) {
                sentence.append(token).append(" ");
            }
            sentenceList.add(sentence.toString());
        }
        for (String sentence : sentenceList) {
            System.out.println(sentence);
        }
    }

    private static NameFinderME loadNameFinder() throws Exception {
        try (InputStream modelIn2 = Test1.class.getResourceAsStream(PERSON_MODEL)) {
            TokenNameFinderModel model2 = new TokenNameFinderModel(modelIn2);
            return new NameFinderME(model2);
        }
    }

    private static Tokenizer loadTokenizer() throws Exception {
        try (InputStream modelIn1 = Test1.class.getResourceAsStream(TOKEN_MODEL)) {
            TokenizerModel model1 = new TokenizerModel(modelIn1);
            TokenizerME tokenizer = new TokenizerME(model1);
            return new TokenizerME(model1);
        }
    }

    private static void lingpipeExamples() {
        List<String> tokenList = new ArrayList<>();
        List<String> whiteList = new ArrayList<>();
        String text = "A sample sentence processed \nby \tthe "
                + "LingPipe tokenizer.";
        text = "Пример обработки предложения \nна русском \tязыке. " + "при помощи токенизатора LingPipe." + "Как- будто бы IDEA - инструмент для работы с NLP.";
        com.aliasi.tokenizer.Tokenizer tokenizer = IndoEuropeanTokenizerFactory.INSTANCE.tokenizer(text.toCharArray(), 0, text.length());
        tokenizer.tokenize(tokenList, whiteList);
        for (String element : tokenList) {
            System.out.print(element + "\n");
        }
        System.out.println();
    }
}
