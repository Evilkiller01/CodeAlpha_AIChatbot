import javax.swing.*;
import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import java.util.List;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.Random;

// --------- NLP + Chatbot Core ---------

class ChatbotNLP {

    private static final Set<String> STOP_WORDS = new HashSet<String>(
            Arrays.asList("a", "an", "the", "is", "am", "are", "was", "were",
                    "in", "on", "at", "of", "for", "to", "and", "or", "but",
                    "with", "about", "from", "by", "as", "it", "this", "that",
                    "you", "your", "i", "me", "my")
    );

    // Basic preprocessing: lowercase, remove punctuation, split, remove stopwords
    public static List<String> preprocess(String text) {
        text = text.toLowerCase();
        text = text.replaceAll("[^a-z0-9\\s]", " "); // remove punctuation
        String[] tokens = text.split("\\s+");

        List<String> result = new ArrayList<String>();
        for (String t : tokens) {
            if (t.length() == 0) continue;
            if (!STOP_WORDS.contains(t)) {
                // simple pseudo-stemming: remove common suffixes
                t = stem(t);
                result.add(t);
            }
        }
        return result;
    }

    private static String stem(String word) {
        // Very naive stemmer just for demo
        if (word.endsWith("ing") && word.length() > 4) {
            return word.substring(0, word.length() - 3);
        }
        if (word.endsWith("ed") && word.length() > 3) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("es") && word.length() > 3) {
            return word.substring(0, word.length() - 2);
        }
        if (word.endsWith("s") && word.length() > 3) {
            return word.substring(0, word.length() - 1);
        }
        return word;
    }

    // Jaccard similarity between two token lists (0 to 1)
    public static double jaccardSimilarity(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;

        Set<String> setA = new HashSet<String>(a);
        Set<String> setB = new HashSet<String>(b);

        Set<String> intersection = new HashSet<String>(setA);
        intersection.retainAll(setB);

        Set<String> union = new HashSet<String>(setA);
        union.addAll(setB);

        return (double) intersection.size() / (double) union.size();
    }
}

// Simple intent model
class Intent {
    private String name;
    private List<String> patterns;
    private List<String> responses;

    public Intent(String name) {
        this.name = name;
        this.patterns = new ArrayList<String>();
        this.responses = new ArrayList<String>();
    }

    public String getName() {
        return name;
    }

    public void addPattern(String pattern) {
        this.patterns.add(pattern);
    }

    public void addResponse(String response) {
        this.responses.add(response);
    }

    public List<String> getPatterns() {
        return patterns;
    }

    public String getRandomResponse() {
        if (responses.isEmpty()) return "I'm not sure how to respond to that.";
        Random r = new Random();
        return responses.get(r.nextInt(responses.size()));
    }
}

class SimpleAIChatbotCore {

    private List<Intent> intents;

    public SimpleAIChatbotCore() {
        intents = new ArrayList<Intent>();
        buildIntents();
    }

    // Create some basic intents (like training data)
    private void buildIntents() {
        // Greeting
        Intent greet = new Intent("greeting");
        greet.addPattern("hi");
        greet.addPattern("hello");
        greet.addPattern("hey");
        greet.addPattern("good morning");
        greet.addPattern("good evening");
        greet.addResponse("Hello! How can I help you today?");
        greet.addResponse("Hi there! What can I do for you?");
        greet.addResponse("Hey! Ask me anything.");
        intents.add(greet);

        // Goodbye
        Intent bye = new Intent("goodbye");
        bye.addPattern("bye");
        bye.addPattern("goodbye");
        bye.addPattern("see you");
        bye.addResponse("Goodbye! Have a great day.");
        bye.addResponse("See you soon!");
        bye.addResponse("Bye! It was nice talking to you.");
        intents.add(bye);

        // Thanks
        Intent thanks = new Intent("thanks");
        thanks.addPattern("thank you");
        thanks.addPattern("thanks");
        thanks.addPattern("thank you so much");
        thanks.addResponse("You're welcome!");
        thanks.addResponse("No problem.");
        thanks.addResponse("Happy to help!");
        intents.add(thanks);

        // About bot
        Intent about = new Intent("about_bot");
        about.addPattern("who are you");
        about.addPattern("what are you");
        about.addPattern("are you a robot");
        about.addPattern("tell me about yourself");
        about.addResponse("I'm a simple AI chatbot built in Java.");
        about.addResponse("I'm a Java-based chatbot using basic NLP and rule-based logic.");
        intents.add(about);

        // Help / generic
        Intent help = new Intent("help");
        help.addPattern("help");
        help.addPattern("what can you do");
        help.addPattern("features");
        help.addResponse("I can answer basic greetings, talk about myself, and demonstrate simple NLP.");
        help.addResponse("I'm here as a demo AI chatbot using Java, NLP, and a GUI.");
        intents.add(help);
    }

    // Core: choose best intent using similarity
    public String getResponse(String userMessage) {
        List<String> userTokens = ChatbotNLP.preprocess(userMessage);

        double bestScore = 0.0;
        Intent bestIntent = null;

        for (Intent intent : intents) {
            for (String pattern : intent.getPatterns()) {
                List<String> patternTokens = ChatbotNLP.preprocess(pattern);
                double score = ChatbotNLP.jaccardSimilarity(userTokens, patternTokens);
                if (score > bestScore) {
                    bestScore = score;
                    bestIntent = intent;
                }
            }
        }

        // threshold: if similarity too low, fallback
        if (bestIntent != null && bestScore >= 0.2) {
            return bestIntent.getRandomResponse() +
                    " (intent: " + bestIntent.getName() +
                    ", score: " + String.format("%.2f", bestScore) + ")";
        } else {
            // simple rule-based fallback
            String lower = userMessage.toLowerCase();
            if (lower.contains("time")) {
                return "I can't show real system time here, but imagine I just told you the current time 😀";
            }
            if (lower.contains("name")) {
                return "You can call me JavaChatBot.";
            }
            return "I'm not sure I understood that. Could you rephrase?";
        }
    }
}

// --------- GUI Class ---------

public class AIChatbot extends JFrame {

    private JTextArea chatArea;
    private JTextField inputField;
    private JButton sendButton;

    private SimpleAIChatbotCore botCore;

    public AIChatbot() {
        super("AI Chatbot - Java + NLP Demo");

        botCore = new SimpleAIChatbotCore();

        initUI();
    }

    private void initUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        chatArea = new JTextArea();
        chatArea.setEditable(false);
        chatArea.setLineWrap(true);
        chatArea.setWrapStyleWord(true);

        JScrollPane scrollPane = new JScrollPane(chatArea);

        inputField = new JTextField();
        sendButton = new JButton("Send");

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(sendButton, BorderLayout.EAST);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(scrollPane, BorderLayout.CENTER);
        getContentPane().add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        sendButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        inputField.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });

        // Initial greeting
        appendBotMessage("Hello! I'm your Java AI Chatbot.\nAsk me something like 'hi', 'who are you', 'help', etc.");
    }

    private void sendMessage() {
        String userText = inputField.getText().trim();
        if (userText.length() == 0) {
            return;
        }

        appendUserMessage(userText);
        inputField.setText("");

        // Get bot response via NLP + intent logic
        String botReply = botCore.getResponse(userText);
        appendBotMessage(botReply);
    }

    private void appendUserMessage(String message) {
        chatArea.append("You: " + message + "\n");
    }

    private void appendBotMessage(String message) {
        chatArea.append("Bot: " + message + "\n\n");
        // Auto scroll to bottom
        chatArea.setCaretPosition(chatArea.getDocument().getLength());
    }

    public static void main(String[] args) {
        // Run on Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                AIChatbot botWindow = new AIChatbot();
                botWindow.setVisible(true);
            }
        });
    }
}
