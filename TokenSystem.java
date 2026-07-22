import java.util.LinkedList;
import java.util.Queue;

// ---------- TokenSystem: manages customer service tokens using Queue (FIFO) ----------
class TokenSystem {
    private Queue<String> tokenQueue = new LinkedList<>();
    private int tokenCounter = 0;

    public int generateToken(String customerName) {
        tokenCounter++;
        String tokenEntry = "Token-" + tokenCounter + " (" + customerName + ")";
        tokenQueue.add(tokenEntry);
        System.out.println(">> Token Generated: " + tokenEntry);
        return tokenCounter;
    }

    public void serveNextToken() {
        if (tokenQueue.isEmpty()) {
            System.out.println(">> No customers waiting in queue.");
        } else {
            String served = tokenQueue.poll();
            System.out.println(">> Now Serving: " + served);
        }
    }

    public void showQueue() {
        if (tokenQueue.isEmpty()) {
            System.out.println(">> Token queue is empty.");
            return;
        }
        System.out.println("---- Waiting Queue ----");
        for (String t : tokenQueue) {
            System.out.println(t);
        }
    }
}
