import com.aliasi.chunk.Chunk;
import com.aliasi.chunk.Chunking;
import com.aliasi.sentences.IndoEuropeanSentenceModel;
import com.aliasi.sentences.SentenceChunker;
import com.aliasi.tokenizer.IndoEuropeanTokenizerFactory;
import com.aliasi.tokenizer.Tokenizer;
import com.aliasi.tokenizer.TokenizerFactory;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
import edu.stanford.nlp.process.CoreLabelTokenFactory;
import edu.stanford.nlp.process.DocumentPreprocessor;
import edu.stanford.nlp.process.PTBTokenizer;
import edu.stanford.nlp.process.WordToSentenceProcessor;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.StringReader;
import java.text.BreakIterator;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.io.*;
import opennlp.tools.sentdetect.SentenceDetectorME;
import opennlp.tools.sentdetect.SentenceModel;
import opennlp.tools.util.Span;
public class Sentence1 {
    private static String paragraph = "При определении окончания предложений " + "необходимо учитывать несколько факторов. "
            + "Предложения могут заканчиваться восклицательными знаками! Или вопросительными знаками? " +
            "Внутри предложений можно встретить числа, например, 3.14159, сокращения, например, в выражении \"и т.д.\" " +
            "и, возможно, многоточия либо внутри предложения..., либо в конце предложения...";
    private static String paragraph1 = " При определении окончания предложений " + "необходимо учитывать несколько факторов ."
            + "Предложения могут заканчиваться восклицательными знаками! Или вопросительными знаками?" +
            "Внутри предложений можно встретить числа, например, 3,14159, сокращения, например, в выражении \"и т.д.\" " +
            "и, возможно, многоточия либо внутри предложения...., либо в конце предложения..";

    private static String paragraph2 = "When determining the end of sentences "
            + "we need to consider several factors. Sentences may end with "
            + "exclamation marks! Or possibly questions marks? Within "
            + "sentences we may find numbers like 3.14159, abbreviations "
            + "such as found in Mr. Smith, and possibly ellipses either "
            + "within a sentence …, or at the end of a sentence….";

    public static void main(String[] args) {
        //Использование регулярных выражений для определения границ предложений.
        System.out.println("Использование регулярных выражений");
        String pattern = "((?<=[a-z0-9][.?!])|(?<=[a-z0-9][.?!]\\\"))(\\s|\\r\\n)(?=\\\"?[A-Z])";
        String firstPart = "(?<=[a-z0-9][.?!])";
        String secondPart = "(\\s|\\r\\n)(?=\\\"?[A-Z])";
        String regex = "^\\s+[A-Za-z,;'\"\\s]+[.?!]$";

        String simple = "[.?!]";
        String[] splitString = (paragraph.split(simple));
        for (String string : splitString) {
            System.out.println(string);
        }

        System.out.println("\n");
        Pattern sentencePattern = Pattern.compile(
                "# Match a sentence ending in punctuation or EOS.\n"
                        + "[^.!?\\s]    # First char is non-punct, non-ws\n"
                        + "[^.!?]*      # Greedily consume up to punctuation.\n"
                        + "(?:          # Group for unrolling the loop.\n"
                        + "  [.!?]      # (special) inner punctuation ok if\n"
                        + "  (?!['\"]?\\s|$)  # not followed by ws or EOS.\n"
                        + "  [^.!?]*    # Greedily consume up to punctuation.\n"
                        + ")*           # Zero or more (special normal*)\n"
                        + "[.!?]?       # Optional ending punctuation.\n"
                        + "['\"]?       # Optional closing quote.\n"
                        + "(?=\\s|$)",
                Pattern.MULTILINE | Pattern.COMMENTS);
        Matcher matcher = sentencePattern.matcher(paragraph);
        while (matcher.find()) {
            System.out.println(matcher.group());
        }

        //Использование класса java BreakIterator для определения границ предложений.
        System.out.println("\nИспользование класса java BreakIterator");
        Locale currentlocale = new Locale("en", "US");
        BreakIterator sentenceIterator = BreakIterator.getSentenceInstance();
        sentenceIterator.setText(paragraph);

        int boundary = sentenceIterator.first();
        while (boundary != BreakIterator.DONE) {
            int begin = boundary;
            System.out.print(boundary + "-");
            boundary = sentenceIterator.next();
            int end = boundary;
            if (end == BreakIterator.DONE) {
                break;
            }
            System.out.println(boundary + " [" + paragraph.substring(begin, end) + "]");
        }

        //Использование библиотеки OpenNLP для определения границ предложений.
        System.out.println("\n\nИспользование библиотеки OpenNLP");
        try (InputStream modelIn = Sentence1.class.getResourceAsStream("/models/opennlp-ru-ud-gsd-sentence-1.3-2.5.4.bin");
             InputStream modelIn1 = Sentence1.class.getResourceAsStream("/models/opennlp-en-ud-ewt-sentence-1.3-2.5.4.bin");) {
            System.out.println("Результат использования русскоязычной модели: ");
            SentenceModel model = new SentenceModel(modelIn);
            SentenceDetectorME detectorME = new SentenceDetectorME(model);
            String sentences[] = detectorME.sentDetect(paragraph);
            for (String sentence : sentences) {
                System.out.println(sentence);
            }

            double probabilities[] = detectorME.probs();
            for (double probability : probabilities) {
                System.out.println(probability);
            }

            System.out.println("\nРезультат использования англоязычной модели: ");
            SentenceModel model1 = new SentenceModel(modelIn1);
            detectorME = new SentenceDetectorME(model1);
            String sentences1[] = detectorME.sentDetect(paragraph);
            for (String sentence : sentences1) {
                System.out.println(sentence);
            }

            double probabilities1[] = detectorME.probs();
            for (double probability : probabilities1) {
                System.out.println(probability);
            }

            System.out.println("\nОпределение границ предложений с \"испорченными\" пробелами границами: ");
            detectorME = new SentenceDetectorME(model);
            Span spans[] = detectorME.sentPosDetect(paragraph1);
            for (Span span : spans) {
                System.out.println(span);
            }
            for (Span span : spans) {
                System.out.println(span + "[" + paragraph1.substring(span.getStart(), span.getEnd()) + "]");
            }
            for (Span span : spans) {
                System.out.println(span.getProb());

            }

        } catch (IOException e) {
            e.printStackTrace();
        }

        //Использование библиотеки Stanford NLP для определения границ предложений.
        System.out.println("\nИспользование библиотеки Stanford NLP");

        PTBTokenizer ptbTokenizer = new PTBTokenizer(new StringReader(paragraph), new CoreLabelTokenFactory(), null);
        WordToSentenceProcessor wordToSentenceProcessor = new WordToSentenceProcessor();
        List<List<CoreLabel>> sents = wordToSentenceProcessor.process(ptbTokenizer.tokenize());
        for (List<CoreLabel> sent : sents) {
            for (CoreLabel element : sent) {
                System.out.print(element + " ");
            }
            System.out.println();
        }

        System.out.println("\nРаспознавание английских предложений с использованием библиотеки Stanford NLP");
        ptbTokenizer = new PTBTokenizer(new StringReader(paragraph2), new CoreLabelTokenFactory(), null);
        wordToSentenceProcessor = new WordToSentenceProcessor();
        sents = wordToSentenceProcessor.process(ptbTokenizer.tokenize());
        for (List<CoreLabel> sent : sents) {
            for (CoreLabel element : sent) {
                System.out.print(element + " ");
            }
            System.out.println();
            System.out.println("Размер: " + sent.size());
            System.out.println("Окончание фрагмента: " + sent.get(sent.size() - 1).endPosition());
            System.out.println("Окончание фрагмента: " + sent.get(sent.size() - 1));
        }

        //Использование библиотеки Stanford NLP для предобработки анализируемого текста.
        System.out.println("\nИспользование библиотеки Stanford NLP с предобработкой");

        String paragraph3 = "The colour of money is green. Common fraction "
                + "characters such as ½  are converted to the long form 1/2. "
                + "Quotes such as “cat” are converted to their simpler form.";

        ptbTokenizer = new PTBTokenizer(new StringReader(paragraph3), new CoreLabelTokenFactory(), "americanize=true,normalizeFractions=true,quotes=ascii");
        wordToSentenceProcessor = new WordToSentenceProcessor();
        sents = wordToSentenceProcessor.process(ptbTokenizer.tokenize());
        for (List<CoreLabel> sent : sents) {
            for (CoreLabel element : sent) {
                System.out.print(element + " ");
            }
            System.out.println();
        }

        //Использование библиотеки Stanford NLP с классом DocumentPreprocessor.
        System.out.println("\nИспользование библиотеки Stanford NLP с классом DocumentPreprocessor");
        Reader reader = new StringReader(paragraph2);
        DocumentPreprocessor documentPreprocessor = new DocumentPreprocessor(reader);
        for (List sentence : documentPreprocessor) {
            System.out.println(sentence);
        }

        //Использование конвейера (pipeline) библиотекой Stanford NLP
        System.out.println("\nИспользование конвейера (pipeline) библиотекой Stanford NLP");
        Properties properties = new Properties();
        properties.put("annotators", "tokenize, ssplit");
        StanfordCoreNLP pipeline = new StanfordCoreNLP(properties);
        Annotation annotation = new Annotation(paragraph2);
        pipeline.annotate(annotation);
        pipeline.prettyPrint(annotation, System.out);
        Annotation a = pipeline.process(paragraph2);
        System.out.println("--------------");
        System.out.println(a.size());
        System.out.println("--------------");
        System.out.println(annotation);
        System.out.println("--------------");
        System.out.println(annotation.toShorterString("NN"));


    }
}

