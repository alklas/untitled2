import com.aliasi.dict.MapDictionary;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.ling.CoreAnnotations.SentencesAnnotation;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
//import edu.stanford.nlp.util.CoreDocument;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Properties;


import com.aliasi.chunk.Chunk;
import com.aliasi.chunk.Chunker;
import com.aliasi.chunk.Chunking;
import com.aliasi.dict.DictionaryEntry;
import com.aliasi.dict.ExactDictionaryChunker;
import com.aliasi.tokenizer.IndoEuropeanTokenizerFactory;
import com.aliasi.util.AbstractExternalizable;
import edu.stanford.nlp.ie.crf.CRFClassifier;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import opennlp.tools.namefind.NameFinderME;
import opennlp.tools.namefind.NameSample;
import opennlp.tools.namefind.NameSampleDataStream;
import opennlp.tools.namefind.TokenNameFinderEvaluator;
import opennlp.tools.namefind.TokenNameFinderModel;
import opennlp.tools.sentdetect.*;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.*;
public class NER {
    private static final String sentences[] = {"Joe was the last person to see Fred. ",
            "He saw him in Boston at McKenzie's pub at 3:00 where he paid "
                    + "$2.45 for an ale. ",
            "Joe wanted to go to Vermont for the day to visit a cousin who "
                    + "works at IBM, but Sally and he had to look for Fred"};

    private static String regularExpressionText
            = "He left his email address (rgb@colorworks.com) and his "
            + "phone number,800-555-1234. We believe his current address "
            + "is 100 Washington Place, Seattle, CO 12345-1234. I "
            + "understand you can also call at 123-555-1234 between "
            + "8:00 AM and 4:30 most days. His URL is http://example.com "
            + "and he was born on February 25, 1954 or 2/25/1954.";

    private static MapDictionary<String> dictionary;

    public static void main(String[] args) {
        //Использование шаблонов регулярных выражений для поиска именованных объектов
        System.out.println("Использование шаблонов регулярных выражений для поиска именованных объектов:\n");
        String phoneNumberRE = "\\d{3}-\\d{3}-\\d{4}";
        String urlRegex = "\\b(https?|ftp|file|ldap)://"
                + "[-A-Za-z0-9+&@#/%?=~_|!:,.;]"
                + "*[-A-Za-z0-9+&@#/%=~_|]";
        String zipCodeRegEx = "[0-9]{5}(\\-?[0-9]{4})?";
        String emailRegEx = "[a-zA-Z0-9'._%+-]+@"
                + "(?:[a-zA-Z0-9-]+\\.)"
                + "+[a-zA-Z]{2,4}";
        String timeRE = "([01]?[0-9]|2[0-3]):[0-5][0-9]";
        String dateRE = "(0?[1-9]|[12][0-9]|3[01])/(0?[1-9]|1[012])/((19|20)\\\\d\\\\d)";
        dateRE = "((0?[13578]|10|12)(-|\\/)(([1-9])|(0[1-9])|([12])([0-9]?)|(3[01]?))(-|\\/)((19)([2-9])(\\d{1})|(20)([01])(\\d{1})|([8901])(\\d{1}))|(0?[2469]|11)(-|\\/)(([1-9])|(0[1-9])|([12])([0-9]?)|(3[0]?))(-|\\/)((19)([2-9])(\\d{1})|(20)([01])(\\d{1})|([8901])(\\d{1})))";
        Pattern pattern = Pattern.compile(phoneNumberRE + "|" + timeRE + "|" + emailRegEx);

        //regularExpressionText = "(888)555-1111 888-SEL-HIGH 888-555-2222-J88-W3S";

        Matcher matcher = pattern.matcher(regularExpressionText);
        System.out.println("---Поиск текста, совпадающего с шаблоном ...");
        while (matcher.find()) {
            System.out.println(matcher.group() + " [" + matcher.start() + ": " + matcher.end() + "]");
        }
        System.out.println("---Поиск завершён");

        //Использование библиотеки OpenNLP для поиска имён физических лиц
        System.out.println("\n\nИспользование шаблонов регулярных выражений для поиска именованных объектов:\n");
        try (InputStream tokenStream = NER.class.getResourceAsStream("/models/en-token.bin");
             InputStream modelStream = NER.class.getResourceAsStream("/models/en-ner-person.bin");) {

            TokenizerModel tokenModel = new TokenizerModel(tokenStream);
            Tokenizer tokenizer = new TokenizerME(tokenModel);

            TokenNameFinderModel entityModel = new TokenNameFinderModel(modelStream);
            NameFinderME nameFinder = new NameFinderME(entityModel);

            //Обработка одного предложения
            {
                System.out.println("Одиночное предложение");
                StringBuilder builder = new StringBuilder();
                String sentence = "He was the last person to see Fred.";

                String tokens[] = tokenizer.tokenize(sentence);
                Span nameSpans[] = nameFinder.find(tokens);

                for (int i=0; i < nameSpans.length; i++) {
                    System.out.println("Span: " + nameSpans[i].toString());
                    System.out.println("Сущность: " + tokens[nameSpans[i].getStart()]);
                }
            }

            //Обработка нескольких предложений
            System.out.println("\nНесколько предложений");
            for (String sentence : sentences) {
                String tokens[] = tokenizer.tokenize(sentence);
                Span nameSpans[] = nameFinder.find(tokens);
                double[] spanProbs = nameFinder.probs(nameSpans);

                for (int i = 0; i < nameSpans.length; i++) {
                    System.out.println("Span: " + nameSpans[i].toString());
                    System.out.println("Сущность: " + tokens[nameSpans[i].getStart()]);
                    System.out.println("Вероятность: " + spanProbs[i]);
                }
                System.out.println();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        //Работа с несколькими моделями в OpenNLP
        System.out.println("\nИспользование моделей физических лиц, организаций, географических мест");

        try {InputStream tokenStream = NER.class.getResourceAsStream("/models/en-token.bin");
             //Проверка на успешную загрузку ресурса
             if (tokenStream == null) throw new IOException("Ресурс en-token.bin не найден");

             TokenizerModel tokenModel =  new TokenizerModel(tokenStream);
             Tokenizer tokenizer = new TokenizerME(tokenModel);
             String[] modelNames = {"en-ner-person.bin", "en-ner-location.bin", "en-ner-organization.bin"};

             List<String> results = new ArrayList<>();

             for (String modelName : modelNames) {
                 String models1 = "/models/" + modelName;
                 InputStream modelStream = NER.class.getResourceAsStream("/models/" + modelName);
                 System.out.println(models1);
                 if (modelStream == null) {
                     System.err.println("Модель не найдена: " +  modelName);
                     continue;
                 }

                 TokenNameFinderModel entityModel = new TokenNameFinderModel(modelStream);
                 NameFinderME nameFinder = new NameFinderME(entityModel);

                 for (int i = 0; i<sentences.length; i++) {
                     String[] tokens = tokenizer.tokenize(sentences[i]);
                     Span[] spans = nameFinder.find(tokens);

                     for (Span span : spans) {
                         String entityType = modelName.replace(".bin", "").toUpperCase();
                         results.add(String.format("Предложение %d | %s | %s: \"%s\"", i, span, entityType, tokens[span.getStart()]));
                     }
                 }

                 nameFinder.clearAdaptiveData();

             }
             System.out.println("Найденные сущности:");
             for (String result : results) {
                 System.out.println(result);
             }
    } catch (IOException e) {
            e.printStackTrace();
        }
    }
}