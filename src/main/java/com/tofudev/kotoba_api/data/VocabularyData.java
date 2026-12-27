package com.tofudev.kotoba_api.data;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.tofudev.kotoba_api.exception.InvalidRequestException;
import com.tofudev.kotoba_api.model.ExampleSentence;
import com.tofudev.kotoba_api.model.Level;
import com.tofudev.kotoba_api.model.Vocabulary;
import com.tofudev.kotoba_api.model.WordCategory;

public class VocabularyData {

    private VocabularyData(){
    }

    public static List<Vocabulary> load(){
        List<Vocabulary> vocabList = List.of(
            vocab(1L, "学校", "がっこう", "School", Level.N5, WordCategory.NOUN, "毎日学校へ行きます。", "I go to school everyday."),
            vocab(2L, "先生", "せんせい", "Teacher", Level.N5, WordCategory.NOUN,"ミラさんは先生です。", "Miller is a teacher."),
            vocab(3L, "学生", "がくせい", "Student", Level.N5, WordCategory.NOUN,"カリナさんは学生ですか。","Is Karina a student?"),
            vocab(4L, "水", "みず", "Water", Level.N5, WordCategory.NOUN, "水を飲みたいです。","I want to drink water."),
            vocab(5L, "食べる", "たべる", "Eat", Level.N5, WordCategory.VERB, "毎日昼ごはんを何時に食べますか。", "What time do you eat lunch everyday?"),
            vocab(6L, "電車", "でんしゃ", "Train", Level.N5, WordCategory.NOUN, "電車で仕事へ行きます。", "I go to work by train."),
            vocab(7L, "旅行", "りょこう", "Travel", Level.N5, WordCategory.NOUN, "旅行が好きですか。", "Do you like to travel?"),
            vocab(8L, "経験", "けいけん", "Experience", Level.N4, WordCategory.NOUN, "仕事の経験がありますか。", "Do you have work experience?"),
            vocab(9L, "準備", "じゅんび", "Preparation", Level.N4, WordCategory.NOUN, "準備がある？", "Are you ready?"),
            vocab(10L, "必要", "ひつよう", "Necessary", Level.N4, WordCategory.NA_ADJECTIVE, "経験の必要があります。", "You need experience."),
            // N5 nouns
            vocab(11L, "本", "ほん", "Book", Level.N5, WordCategory.NOUN,"この本は面白いです。","This book is interesting."),
            vocab(12L, "友達", "ともだち", "Friend", Level.N5, WordCategory.NOUN,"友達と映画を見ます。","I watch a movie with my friend."),
            vocab(13L, "猫", "ねこ", "Cat", Level.N5, WordCategory.NOUN,"猫が二匹います。","I have two cats."),
            // N5 verbs
            vocab(14L, "飲む", "のむ", "To drink", Level.N5, WordCategory.VERB,"朝コーヒーを飲みます。","I drink coffee in the morning."),
            vocab(15L, "行く", "いく", "To go", Level.N5, WordCategory.VERB,"明日図書館へ行きます。","I will go to the library tomorrow."),
            vocab(16L, "見る", "みる", "To see", Level.N5, WordCategory.VERB,"夜テレビを見ます。","I watch television at night."),
            vocab(17L, "読む", "よむ", "To read", Level.N5, WordCategory.VERB,"寝る前に本を読みます。","I read a book before sleeping."),
            vocab(18L, "書く", "かく", "To write", Level.N5, WordCategory.VERB,"ここに名前を書いてください。","Please write your name here."),
            // N5 i-adjectives
            vocab(19L, "大きい", "おおきい", "Big", Level.N5, WordCategory.I_ADJECTIVE,"あの家は大きいです。","That house is big."),
            vocab(20L, "小さい", "ちいさい", "Small", Level.N5, WordCategory.I_ADJECTIVE,"小さい犬が好きです。","I like small dogs."),
            vocab(21L, "高い", "たかい", "Expensive", Level.N5, WordCategory.I_ADJECTIVE,"この時計は高いです。","This watch is expensive."),
            vocab(22L, "安い", "やすい", "Cheap", Level.N5, WordCategory.I_ADJECTIVE,"この店の野菜は安いです。","The vegetables at this shop are cheap."),
            // N5 na-adjectives
            vocab(23L, "静か", "しずか", "Quiet", Level.N5, WordCategory.NA_ADJECTIVE,"ここは静かな町です。","This is a quiet town."),
            vocab(24L, "元気", "げんき", "Energetic", Level.N5, WordCategory.NA_ADJECTIVE,"弟はとても元気です。","My younger brother is very energetic."),
            // N5 adverbs
            vocab(25L, "とても", "とても", "Very", Level.N5, WordCategory.ADVERB,"今日はとても暑いです。","It is very hot today."),
            vocab(26L, "いつも", "いつも", "Always", Level.N5, WordCategory.ADVERB,"いつも六時に起きます。","I always wake up at six."),
            // N5 expressions
            vocab(27L, "ありがとう", "ありがとう", "Thank you", Level.N5, WordCategory.EXPRESSION,"手伝ってくれてありがとう。","Thank you for helping me."),
            vocab(28L, "おはようございます", "おはようございます","Good morning", Level.N5, WordCategory.EXPRESSION,"先生、おはようございます。","Good morning, teacher."),
            // N4 nouns
            vocab(29L, "約束", "やくそく", "Promise", Level.N4, WordCategory.NOUN,"約束を守ってください。","Please keep your promise."),
            vocab(30L, "理由", "りゆう", "Reason", Level.N4, WordCategory.NOUN,"遅れた理由を教えてください。","Please tell me why you were late."),
            vocab(31L, "文化", "ぶんか", "Culture", Level.N4, WordCategory.NOUN,"日本の文化に興味があります。","I am interested in Japanese culture."),
            vocab(32L, "景色", "けしき", "Scenery", Level.N4, WordCategory.NOUN,"山からの景色はきれいです。","The scenery from the mountain is beautiful."),
            vocab(33L, "将来", "しょうらい", "Future", Level.N4, WordCategory.NOUN,"将来、日本で働きたいです。","I want to work in Japan in the future."),
            vocab(34L, "意見", "いけん", "Opinion", Level.N4, WordCategory.NOUN,"あなたの意見を聞かせてください。","Please share your opinion with me."),
            vocab(35L, "説明", "せつめい", "Explanation", Level.N4, WordCategory.NOUN,"先生の説明は分かりやすいです。","The teacher's explanation is easy to understand."),
            // N4 verbs
            vocab(36L, "手伝う", "てつだう", "To help", Level.N4, WordCategory.VERB,"母の料理を手伝います。","I help my mother with cooking."),
            vocab(37L, "探す", "さがす", "To search", Level.N4, WordCategory.VERB,"なくした鍵を探しています。","I am looking for my lost key."),
            vocab(38L, "選ぶ", "えらぶ", "To choose", Level.N4, WordCategory.VERB,"好きな色を選んでください。","Please choose your favorite color."),
            vocab(39L, "決める", "きめる", "To decide", Level.N4, WordCategory.VERB,"旅行の日を決めました。","I decided on the date of the trip."),
            vocab(40L, "続ける", "つづける", "To continue", Level.N4, WordCategory.VERB,"これからも日本語の勉強を続けます。","I will continue studying Japanese."),
            vocab(41L, "間違える", "まちがえる", "To make a mistake",Level.N4, WordCategory.VERB,"電話番号を間違えました。","I got the phone number wrong."),
            // N4 i-adjectives
            vocab(42L, "珍しい", "めずらしい", "Rare", Level.N4, WordCategory.I_ADJECTIVE,"珍しい鳥を見ました。","I saw a rare bird."),
            vocab(43L, "恥ずかしい", "はずかしい", "Embarrassed",Level.N4, WordCategory.I_ADJECTIVE,"みんなの前で話すのは恥ずかしいです。","I feel embarrassed speaking in front of everyone."),
            vocab(44L, "厳しい", "きびしい", "Strict", Level.N4, WordCategory.I_ADJECTIVE,"私の先生は少し厳しいです。","My teacher is a little strict."),
            // N4 na-adjectives
            vocab(45L, "複雑", "ふくざつ", "Complicated",Level.N4, WordCategory.NA_ADJECTIVE,"この問題は複雑です。","This problem is complicated."),
            vocab(46L, "親切", "しんせつ", "Kind", Level.N4, WordCategory.NA_ADJECTIVE,"駅員さんはとても親切でした。","The station staff were very kind."),
            vocab(47L, "便利", "べんり", "Convenient",Level.N4, WordCategory.NA_ADJECTIVE,"このアプリは便利です。","This application is convenient."),
            // N4 adverbs
            vocab(48L, "きっと", "きっと", "Surely", Level.N4, WordCategory.ADVERB,"明日はきっと晴れるでしょう。","It will surely be sunny tomorrow."),
            vocab(49L, "例えば", "たとえば", "For example",Level.N4, WordCategory.ADVERB,"例えば、どんな料理が好きですか。","For example, what kind of food do you like?"),
            // N4 expressions
            vocab(50L, "お疲れ様です", "おつかれさまです","Thanks for your hard work", Level.N4, WordCategory.EXPRESSION,"皆さん、今日もお疲れ様です。","Thank you all for your hard work today.")
        );

        validateData(vocabList);

        return vocabList;
    }

    public static Vocabulary vocab(
        long id,
        String word,
        String reading,
        String meaning,
        Level level,
        WordCategory category,
        String japanese,
        String english
    ){
        return new Vocabulary(id, word, reading, meaning, level, category, new ExampleSentence(japanese, english));
    }

    private static void validateData(List<Vocabulary> list){
        Set<Long> ids = new HashSet<>();
        Set<String> words = new HashSet<>();

        for(Vocabulary v: list){
            if(v.id() < 0){
                throw new InvalidRequestException("IDs must be greator than zero.");
            }
            if(!ids.add(v.id())){
                throw new InvalidRequestException("Duplicate IDs are not allowed!");
            }
            if(v.word() == null || v.word().isBlank()){
                throw new InvalidRequestException("Word must not be empty.");
            }
            if(!words.add(v.word())){
                throw new InvalidRequestException("Word already exists.");
            }
            if(v.reading() == null || v.reading().isBlank()){
                throw new InvalidRequestException("Reading must not be empty.");
            }
            if(v.meaning() == null || v.meaning().isBlank()){
                throw new InvalidRequestException("Meaning must not be empty.");
            }
            if(v.level() == null){
                throw new InvalidRequestException("Vocabulary must have a level.");
            }
            if(v.category() == null){
                throw new InvalidRequestException("Vocabulary must have a category.");
            }
            if(v.example() == null){
                throw new InvalidRequestException("Vocabulary must have example sentences.");
            }
        }
    }

}
