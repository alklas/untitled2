import com.aliasi.tokenizer.*;
import edu.stanford.nlp.process.CoreLabelTokenFactory;
import edu.stanford.nlp.process.PTBTokenizer;

import opennlp.tools.postag.POSModel;
import opennlp.tools.postag.POSTaggerME;
import opennlp.tools.stemmer.PorterStemmer;
import opennlp.tools.tokenize.Tokenizer;
import opennlp.tools.tokenize.TokenizerModel;
import opennlp.tools.tokenize.TokenizerME;
import opennlp.tools.tokenize.WhitespaceTokenizer;
import opennlp.tools.util.Span;

import java.io.*;
import java.text.BreakIterator;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

//Библиотека LingPipe

import net.sf.extjwnl.JWNLException;
import net.sf.extjwnl.dictionary.Dictionary;
import net.sf.extjwnl.data.IndexWord;
import net.sf.extjwnl.data.Synset;
import net.sf.extjwnl.data.POS;

public class Main {
    public static void main(String[] args) {
        //System.out.println("Русские буквы");
        //Использование класса Scanner для токенизации
        System.out.println("Использование класса Scanner для токенизации");
        Scanner scanner = new Scanner("Let's pause, \nand then reflect.");
        List<String> list = new ArrayList<>();
        //Указываем список разделителей
        scanner.useDelimiter("[ ,.]");

        while (scanner.hasNext()) {
            String token = scanner.next();
            list.add(token);
        }
        for (String token : list) {
            System.out.println(token);
        }

        //Использование метода split() для токенизации
        System.out.println("\nИспользование метода split() для токенизации");
        String text = "Let's pause, \nand then reflect.";
        System.out.println("\nРазделитель для split() - любые пробельные символы");
        String tokens[] = text.split("\\s+");
        for (String token : tokens) {
            System.out.println(token);
        }

        System.out.println("\nРазделитель для split() - пробел, запятая и точка");
        String tokens1[] = text.split("[ ,.]");
        for (String token : tokens1) {
            System.out.println(token);
        }

        //Использование класса BreakIterator для токенизации
        System.out.println("\nИспользование класса BreakIterator для токенизации");
        Locale currentLocale = new Locale("en", "US");
        BreakIterator wordIterator = BreakIterator.getWordInstance();
        wordIterator.setText(text);
        int boundary = wordIterator.first();
        while (boundary != BreakIterator.DONE) {
            int begin = boundary;
            System.out.print(boundary + "-");
            boundary = wordIterator.next();
            int end = boundary;
            if (end == BreakIterator.DONE) break;
            System.out.println(boundary + " [" + text.substring(begin, end) + "]");
        }

        //Использование класса StreamTokenizer для токенизации
        System.out.println("\n\nИспользование класса StreamTokenizer для токенизации");
        try {
            StreamTokenizer tokenizer = new StreamTokenizer(new StringReader(text));
            boolean isEOF = false;
            while (!isEOF) {
                int token = tokenizer.nextToken();
                switch (token) {
                    case StreamTokenizer.TT_EOF:
                        isEOF = true;
                        break;
                    case StreamTokenizer.TT_EOL:
                        break;
                    case StreamTokenizer.TT_WORD:
                        System.out.println(tokenizer.sval);
                        break;
                    case StreamTokenizer.TT_NUMBER:
                        System.out.println(tokenizer.nval);
                        break;
                    default:
                        System.out.println((char) token);
                }
            }

            System.out.println("\nПри объявлении запятой и апострофа в качестве обычных символов:");

            tokenizer = new StreamTokenizer(new StringReader(text));
            tokenizer.ordinaryChar('\'');
            tokenizer.ordinaryChar(',');
            isEOF = false;
            while (!isEOF) {
                int token = tokenizer.nextToken();
                switch (token) {
                    case StreamTokenizer.TT_EOF:
                        isEOF = true;
                        break;
                    case StreamTokenizer.TT_EOL:
                        break;
                    case StreamTokenizer.TT_WORD:
                        System.out.println(tokenizer.sval);
                        break;
                    case StreamTokenizer.TT_NUMBER:
                        System.out.println(tokenizer.nval);
                        break;
                    default:
                        System.out.println((char) token);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        //Использование класса StringTokenizer для токенизации
        System.out.println("\nИспользование класса StreamTokenizer для токенизации");
        StringTokenizer st = new StringTokenizer(text);
        while (st.hasMoreTokens()) {
            System.out.println(st.nextToken());
        }

        //Использование класса TokenizerME из библиотеки OpenNLP
        System.out.println("\nИспользование класса TokenizerME из библиотеки OpenNLP для токенизации");
        String text1 = "Добро пожаловать в OpenNLP! Её можно использовать с разными языками. Как- будто бы IDEA - инструмент для работы с NLP.\n";
        try {
            InputStream modelIn = Main.class.getResourceAsStream("/models/en-token.bin");
            InputStream modelIn1 = Main.class.getResourceAsStream("/models/opennlp-ru-ud-gsd-tokens-1.3-2.5.4.bin");

            TokenizerModel model = new TokenizerModel(modelIn);
            Tokenizer tokenizer = new TokenizerME(model);
            String tokens2[] = tokenizer.tokenize(text);
            for (String token : tokens2)
                System.out.println(token);

            System.out.println();
            model = new TokenizerModel(modelIn1);
            tokenizer = new TokenizerME(model);
            String tokens3[] = tokenizer.tokenize(text1);
            for (String token : tokens3)
                System.out.println(token);
        } catch (IOException e) {
            e.printStackTrace();
        }

        //Использование класса WhiteSpaceTokenizer из библиотеки OpenNLP
        System.out.println("\nИспользование класса WhiteSpaceTokenizer из библиотеки OpenNLP для токенизации");
        String tokens4[] = WhitespaceTokenizer.INSTANCE.tokenize(text);
        for (String token : tokens4)
            System.out.println(token);

        System.out.println();
        tokens4 = WhitespaceTokenizer.INSTANCE.tokenize(text1);
        for (String token : tokens4)
            System.out.println(token);

        //Использование токенизации с помощью библиотеки LingPipe
        System.out.println("\nИспользование токенизации с помощью библиотеки LingPipe");

        char textArray[] = text.toCharArray();
        TokenizerFactory tokenizerFactory = IndoEuropeanTokenizerFactory.INSTANCE;
        com.aliasi.tokenizer.Tokenizer tokenizer = tokenizerFactory.tokenizer(textArray, 0, textArray.length);
        for (String token : tokenizer)
            System.out.println(token);

        //Stanford NLP-токенизация
        System.out.println("\nРезультат разбиения предложений на токены при помощи Stanford NLP:\n");
        PTBTokenizer ptb = new PTBTokenizer(
                new StringReader(text), new CoreLabelTokenFactory(), null);
        while (ptb.hasNext())
            System.out.println(ptb.next());

        //Лемматизация при помощи библиотеки OpenNLP
        System.out.println("\nЛемматизация с помощью библиотеки OpenNLP");
        String text2 = "And it’s not just the NYT. It’s a globalist, well-funded, organized, and synchronized US/UK/EU deep-state-aligned fake media machine—targeting traditional values, common sense, economic prosperity — and therefore President Trump, his team, his peace efforts, and Russia.";
        try {
            Dictionary dictionary = Dictionary.getDefaultResourceInstance();
            tokens4 = WhitespaceTokenizer.INSTANCE.tokenize(text2);
            for (String token : tokens4) {
                try {
                    IndexWord indexWord = dictionary.lookupIndexWord(POS.VERB, token);
                    if (indexWord != null) {
                        Synset[] senses = indexWord.getSenses().toArray(new Synset[0]);
                        System.out.println("Для токена: " + token + " леммы: ");
                        for (Synset sense : senses) {
                            System.out.println(" " + sense.getWords().get(0).getLemma());
                        }
                    }
                } catch (JWNLException e) {
                    System.out.println("Для токена: " + token + " лемма не найдена");
                }
            }
        } catch (JWNLException e) {
            Logger.getLogger(Main.class.getName()).log(Level.SEVERE, null, e);
        }

        //Стэмминг при помощи библиотеки OpenNLP
        System.out.println("\nСтэмминг с помощью библиотеки OpenNLP");
        String words[] = {"bank", "banking", "banks", "banker", "banked", "bankart"};
        PorterStemmer porterStemmer = new PorterStemmer();
        for (String word : words) {
            String stem = porterStemmer.stem(word);
            System.out.println("Для слова " + word + " результат стэмминга: " + stem);
        }

        String words1[] = {"банк", "банковать", "банки", "банкир", "банковый", "банка"};
        PorterStemmer porterStemmer1 = new PorterStemmer();
        for (String word : words1) {
            String stem = porterStemmer1.stem(word);
            System.out.println("Для слова " + word + " результат стэмминга: " + stem);
        }

            //Стэмминг при помощи библиотеки LingPipe
            System.out.println("\nСтэмминг с помощью библиотеки LingPipe");
            TokenizerFactory tokenizerFactory1 = IndoEuropeanTokenizerFactory.INSTANCE;
            TokenizerFactory porterFactory = new PorterStemmerTokenizerFactory(tokenizerFactory1);
            String[] stems = new String[words.length];
            for (int i = 0; i < words.length; i++) {
                Tokenization tokenizer1 = new Tokenization(words[i], porterFactory);
                stems = tokenizer1.tokens();
                System.out.print("Слово: " + words[i]);
                for (String stem : stems) {
                    System.out.println(" результат стэмминга: " + stem);
                }
            }

            //Пример нормализации текста при помощи библиотеки LingPipe
            System.out.println("\nПример нормализации текста при помощи библиотеки LingPipe");

            TokenizerFactory tokenizerFactory2 = IndoEuropeanTokenizerFactory.INSTANCE;
            tokenizerFactory2 = new LowerCaseTokenizerFactory(tokenizerFactory2);
            tokenizerFactory2 = new EnglishStopTokenizerFactory(tokenizerFactory2);
            tokenizerFactory2 = new PorterStemmerTokenizerFactory(tokenizerFactory2);
            System.out.println(tokenizerFactory2.tokenizer(text2.toCharArray(), 0, text2.length()));
            com.aliasi.tokenizer.Tokenizer tokenizer2 = tokenizerFactory2.tokenizer(text2.toCharArray(), 0, text2.length());
            for (String token : tokenizer2) {
                System.out.println(token);
            }

            //Пример определения частей речи при помощи библиотеки OpenNLP
            System.out.println("\nПример определения частей речи при помощи библиотеки OpenNLP");
            try (InputStream modelIn4 = Main.class.getResourceAsStream("/models/opennlp-ru-ud-gsd-pos-1.2-2.5.0.bin")) {
                if (modelIn4 == null) throw new AssertionError();
                POSModel model4 = new POSModel(modelIn4);
                POSTaggerME tagger = new POSTaggerME(model4);
                String[] tokens5 = WhitespaceTokenizer.INSTANCE.tokenize(text1);
                String[] tags = tagger.tag(tokens5);
                for (int i = 0; i < tokens5.length; i++)
                    System.out.println(tokens5[i] + " [" + tags[i] + "]");
            } catch (IOException e) {
                e.printStackTrace();
            }
            ;
        }
    }
