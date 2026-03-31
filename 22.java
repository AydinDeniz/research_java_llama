import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.List;

class Block {
    private String data;
    private String previousHash;
    private String hash;

    public Block(String data, String previousHash) {
        this.data = data;
        this.previousHash = previousHash;
        this.hash = calculateHash();
    }

    public String calculateHash() {
        String input = data + previousHash;
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(input.getBytes());
            return bytesToHex(hashBytes);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String getHash() {
        return hash;
    }

    public String getPreviousHash() {
        return previousHash;
    }

    private String bytesToHex(byte[] bytes) {
        StringBuilder hexString = new StringBuilder();
        for (byte b : bytes) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}

class Blockchain {
    private List<Block> blocks;

    public Blockchain() {
        blocks = new ArrayList<>();
        blocks.add(new Block("Genesis Block", "0"));
    }

    public void addBlock(String data) {
        Block previousBlock = blocks.get(blocks.size() - 1);
        Block newBlock = new Block(data, previousBlock.getHash());
        blocks.add(newBlock);
    }

    public List<Block> getBlocks() {
        return blocks;
    }
}

class Voter {
    private String name;
    private String vote;

    public Voter(String name) {
        this.name = name;
    }

    public void castVote(String vote) {
        this.vote = vote;
    }

    public String getVote() {
        return vote;
    }
}

public class VotingSystem {
    private Blockchain blockchain;
    private List<Voter> voters;

    public VotingSystem() {
        blockchain = new Blockchain();
        voters = new ArrayList<>();
    }

    public void addVoter(Voter voter) {
        voters.add(voter);
    }

    public void castVote(Voter voter, String vote) {
        voter.castVote(vote);
        blockchain.addBlock(vote);
    }

    public void tallyVotes() {
        for (Block block : blockchain.getBlocks()) {
            System.out.println(block.getHash());
        }
    }

    public static void main(String[] args) {
        VotingSystem votingSystem = new VotingSystem();
        Voter voter1 = new Voter("John");
        Voter voter2 = new Voter("Jane");
        votingSystem.addVoter(voter1);
        votingSystem.addVoter(voter2);
        votingSystem.castVote(voter1, "Candidate A");
        votingSystem.castVote(voter2, "Candidate B");
        votingSystem.tallyVotes();
    }
}