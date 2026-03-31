import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

public class Block {
    private String data;
    private String previousHash;
    private long timestamp;
    private String hash;
    private int nonce;

    public Block(String data, String previousHash, long timestamp) {
        this.data = data;
        this.previousHash = previousHash;
        this.timestamp = timestamp;
        this.hash = calculateHash();
        this.nonce = 0;
    }

    public String calculateHash() {
        String input = this.previousHash + this.timestamp + this.data + this.nonce;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes());
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public void mineBlock(int difficulty) {
        String target = new String(new char[difficulty]).replace('\0', '0');
        while (!this.hash.substring(0, difficulty).equals(target)) {
            this.nonce++;
            this.hash = calculateHash();
        }
    }

    public String getHash() {
        return this.hash;
    }

    public String getPreviousHash() {
        return this.previousHash;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}

class Blockchain {
    private List<Block> chain;
    private int difficulty;

    public Blockchain(int difficulty) {
        this.chain = new ArrayList<>();
        this.difficulty = difficulty;
        Block genesisBlock = new Block("Genesis Block", "0", System.currentTimeMillis());
        genesisBlock.mineBlock(difficulty);
        this.chain.add(genesisBlock);
    }

    public void addBlock(Block block) {
        block.mineBlock(this.difficulty);
        this.chain.add(block);
    }

    public boolean isValid() {
        for (int i = 1; i < this.chain.size(); i++) {
            Block currentBlock = this.chain.get(i);
            Block previousBlock = this.chain.get(i - 1);
            if (!currentBlock.getHash().equals(currentBlock.calculateHash())) {
                return false;
            }
            if (!currentBlock.getPreviousHash().equals(previousBlock.getHash())) {
                return false;
            }
        }
        return true;
    }
}

class Transaction {
    private String sender;
    private String recipient;
    private double amount;

    public Transaction(String sender, String recipient, double amount) {
        this.sender = sender;
        this.recipient = recipient;
        this.amount = amount;
    }

    public String toString() {
        return this.sender + " sent " + this.amount + " to " + this.recipient;
    }
}

public class Main {
    public static void main(String[] args) {
        Blockchain blockchain = new Blockchain(2);
        Transaction transaction1 = new Transaction("Alice", "Bob", 10.0);
        Transaction transaction2 = new Transaction("Bob", "Charlie", 5.0);
        Block block1 = new Block(transaction1.toString(), blockchain.chain.get(blockchain.chain.size() - 1).getHash(), System.currentTimeMillis());
        blockchain.addBlock(block1);
        Block block2 = new Block(transaction2.toString(), blockchain.chain.get(blockchain.chain.size() - 1).getHash(), System.currentTimeMillis());
        blockchain.addBlock(block2);
        System.out.println("Is blockchain valid? " + blockchain.isValid());
    }
}