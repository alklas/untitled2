import com.aliasi.classify.ConditionalClassification;
import com.aliasi.hmm.HiddenMarkovModel;
import com.aliasi.hmm.HmmDecoder;
import com.aliasi.tag.ScoredTagging;
import com.aliasi.tag.TagLattice;
import com.aliasi.tag.Tagging;
import com.aliasi.tokenizer.IndoEuropeanTokenizerFactory;
import com.aliasi.tokenizer.Tokenizer;
import com.aliasi.tokenizer.TokenizerFactory;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.*;
import java.io.ObjectInputStream;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import opennlp.tools.chunker.ChunkerME;
import opennlp.tools.chunker.ChunkerModel;
import opennlp.tools.postag.MutableTagDictionary;
import opennlp.tools.postag.POSDictionary;
import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerFactory;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import opennlp.tools.util.Sequence;
import opennlp.tools.util.Span;

public class POS_tagging {
    private static String sentences[] = {
            "The voyage of the Abraham Lincoln was for a long time marked by no special incident.",
            "But one circumstance happened which showed the wonderful dexterity of Ned Land, and proved what confidence we might place in him.",
            "The 30th of June, the frigate spoke some American whalers, from whom we learned that they knew nothing about the narwhal.",
            "But one of them, the captain of the Monroe, knowing that Ned Land had shipped on board the Abraham Lincoln, begged for his help in chasing a whale they had in sight."};
    private static String theSentence
            = "The voyage of the Abraham Lincoln was for a long time marked by "
            + "no special incident.";
    private static String[] sentence = {"The", "voyage", "of", "the",
            "Abraham", "Lincoln", "was", "for", "a", "long", "time", "marked",
            "by", "no", "special", "incident"};
    public static void main(String[] args) {
        System.out.println("Определение частей речи в OpenNLP:");
        try (InputStream modelIn = POS_tagging.class.getResourceAsStream("/models/en-pos-maxent.bin"))
             {
                 POSModel model = new POSModel(modelIn);
                 POSTaggerME tagger = new POSTaggerME(model);


                 String tags[] = tagger.tag(sentence);
                 double probs[] = tagger.probs();

                 for (int i = 0; i < sentence.length; i++) {
                     System.out.print(sentence[i] + "/" +  tags[i] + " ");
                 }
                 System.out.println();
                 System.out.println("Набор предложений");
                 Sequence topSequences[] = tagger.topKSequences(sentence);
                 for(int i = 0; i < topSequences.length; i++) {
                     System.out.println(topSequences[i]);
                 }
                 System.out.println();

                 System.out.println("точность и вероятность");
                 for (int i = 0; i < topSequences.length; i++) {
                     List<String> outcomes = topSequences[i].getOutcomes();
                     double probabilities[] = topSequences[i].getProbs();
                     for (int j = 0; j < outcomes.size(); j++) {
                         System.out.printf("%s/%5.3f ", outcomes.get(j), probabilities[j]);
                     }
                     System.out.println();
                 }
                 System.out.println();
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }
}
