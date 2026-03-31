import java.util.ArrayList;
import java.util.List;
import java.util.Random;

// Individual class
class Individual {
    private List<Integer> genes;
    private double fitness;

    public Individual(List<Integer> genes) {
        this.genes = genes;
        this.fitness = calculateFitness();
    }

    public double getFitness() {
        return fitness;
    }

    public List<Integer> getGenes() {
        return genes;
    }

    private double calculateFitness() {
        // Calculate fitness based on the genes
        // For example, for the traveling salesman problem, fitness could be the total distance of the route
        double fitness = 0;
        for (int i = 0; i < genes.size() - 1; i++) {
            fitness += distance(genes.get(i), genes.get(i + 1));
        }
        return fitness;
    }

    private double distance(int city1, int city2) {
        // Calculate the distance between two cities
        // For example, using the Euclidean distance
        return Math.sqrt(Math.pow(city1 - city2, 2));
    }
}

// Genetic algorithm class
class GeneticAlgorithm {
    private List<Individual> population;
    private int populationSize;
    private double mutationRate;
    private double crossoverRate;
    private Random random;

    public GeneticAlgorithm(int populationSize, double mutationRate, double crossoverRate) {
        this.populationSize = populationSize;
        this.mutationRate = mutationRate;
        this.crossoverRate = crossoverRate;
        this.population = new ArrayList<>();
        this.random = new Random();
        initializePopulation();
    }

    public void run(int generations) {
        for (int i = 0; i < generations; i++) {
            selection();
            crossover();
            mutation();
            evaluation();
        }
    }

    private void initializePopulation() {
        for (int i = 0; i < populationSize; i++) {
            List<Integer> genes = new ArrayList<>();
            for (int j = 0; j < 10; j++) {
                genes.add(random.nextInt(10));
            }
            population.add(new Individual(genes));
        }
    }

    private void selection() {
        // Select the fittest individuals
        population.sort((a, b) -> Double.compare(a.getFitness(), b.getFitness()));
        population = population.subList(0, populationSize / 2);
    }

    private void crossover() {
        // Perform crossover (recombination) of the selected individuals
        for (int i = 0; i < populationSize / 2; i++) {
            Individual parent1 = population.get(i);
            Individual parent2 = population.get(random.nextInt(populationSize / 2));
            List<Integer> childGenes = new ArrayList<>();
            for (int j = 0; j < parent1.getGenes().size(); j++) {
                if (random.nextDouble() < crossoverRate) {
                    childGenes.add(parent1.getGenes().get(j));
                } else {
                    childGenes.add(parent2.getGenes().get(j));
                }
            }
            population.add(new Individual(childGenes));
        }
    }

    private void mutation() {
        // Perform mutation of the individuals
        for (Individual individual : population) {
            if (random.nextDouble() < mutationRate) {
                List<Integer> genes = individual.getGenes();
                int index = random.nextInt(genes.size());
                genes.set(index, random.nextInt(10));
                individual = new Individual(genes);
            }
        }
    }

    private void evaluation() {
        // Evaluate the fitness of the individuals
        for (Individual individual : population) {
            individual.getFitness();
        }
    }

    public Individual getFittestIndividual() {
        // Return the fittest individual
        population.sort((a, b) -> Double.compare(a.getFitness(), b.getFitness()));
        return population.get(0);
    }
}

public class Main {
    public static void main(String[] args) {
        GeneticAlgorithm geneticAlgorithm = new GeneticAlgorithm(100, 0.01, 0.5);
        geneticAlgorithm.run(100);
        Individual fittestIndividual = geneticAlgorithm.getFittestIndividual();
        System.out.println("Fittest individual: " + fittestIndividual.getGenes());
        System.out.println("Fitness: " + fittestIndividual.getFitness());
    }
}