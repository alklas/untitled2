import com.aliasi.dict.MapDictionary;
import edu.stanford.nlp.ling.CoreAnnotations;
import edu.stanford.nlp.ling.CoreLabel;
import edu.stanford.nlp.ling.CoreAnnotations.SentencesAnnotation;
import edu.stanford.nlp.pipeline.Annotation;
import edu.stanford.nlp.pipeline.StanfordCoreNLP;
//import edu.stanford.nlp.util.CoreDocument;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;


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

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import opennlp.tools.namefind.*;
import opennlp.tools.sentdetect.*;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.util.*;

import static opennlp.tools.namefind.TokenNameFinderFactory.create;
public class Learn_NER {
    public static void main(String[] args) throws IOException {
        InputStream trainStream = Learn_NER.class.getClassLoader().getResourceAsStream("en-ner-person.train");
        if (trainStream == null) {
            System.err.println("en-ner-person.train не найден");
            return;
        }
        try (OutputStream modelOutputStream = new BufferedOutputStream(new FileOutputStream("modelFile.bin"))) {
            InputStreamFactory isfTrain = new MarkableFileInputStreamFactory(new File(Learn_NER.class.getClassLoader().getResource("en-ner-person.train").getFile()));
            ObjectStream<String> lineStreamTrain = new PlainTextByLineStream(isfTrain, StandardCharsets.UTF_8);
            ObjectStream<NameSample> sampleStreamTrain = new NameSampleDataStream(lineStreamTrain);

            TokenNameFinderModel model = NameFinderME.train("en", "person", sampleStreamTrain,
                    TrainingParameters.defaultParams(), TokenNameFinderFactory.create(null, null,
                            Collections.emptyMap(), new BioCodec()));

            model.serialize(modelOutputStream);
            System.out.println("Модель сохранена в файле modelFile.bin");

            //Оценка параметров модели
            try {
                InputStreamFactory isfEval = new MarkableFileInputStreamFactory(new File(Learn_NER.class.getClassLoader().getResource("en-ner-person.eval").getFile()));
                ObjectStream<String> lineStreamEval = new PlainTextByLineStream(isfEval, StandardCharsets.UTF_8);
                ObjectStream<NameSample> sampleStreamEval = new NameSampleDataStream(lineStreamEval);

                TokenNameFinderEvaluator evaluator = new TokenNameFinderEvaluator(new NameFinderME(model));
                evaluator.evaluate(sampleStreamEval);
                System.out.println("F-measure: " + evaluator.getFMeasure());
            } catch (Exception e) {
                System.out.println("Оценка пропущена: " + e.getMessage());
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        //Пример использования обученной модели для поиска имён:
        try (InputStream modelIn = new FileInputStream("modelFile.bin")) {
            TokenNameFinderModel model = new TokenNameFinderModel(modelIn);
            NameFinderME nameFinder = new NameFinderME(model);

            String[] testSentences = {"John Smith met Mary Johnson at Google.",
                    "I saw Bob Davis in the park.",
                    "Alice Brown works with Tom Wilson."
            };

            for (String sentence : testSentences) {
                String[] tokens = sentence.split("\\s+");
                Span[] names = nameFinder.find(tokens);

                System.out.println("\nПредложение: " + sentence);
                System.out.println("\nНайденные имена: " + Arrays.toString(names));

                for (Span name : names) {
                    String foundName = String.join(" ", Arrays.copyOfRange(tokens, name.getStart(), name.getEnd()));
                    System.out.println(" ->" + foundName);
                }
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
