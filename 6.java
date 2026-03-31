import java.util.*;

class City {
    int x, y;

    public City(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public double distanceTo(City city) {
        int dx = Math.abs(x - city.x);
        int dy = Math.abs(y - city.y);
        return Math.sqrt(dx * dx + dy * dy);
    }
}

class Individual {
    List<City> cities;
    double fitness;

    public Individual(List<City> cities) {
        this.cities = new ArrayList<>(cities);
        this.fitness = calculateFitness();
    }

    public double calculateFitness() {
        double distance = 0;
        for (int i = 0; i < cities.size() - 1; i++) {
            distance += cities.get(i).distanceTo(cities.get(i + 1));
        }
        distance += cities.get(cities.size() - 1).distanceTo(cities.get(0));
        return distance;
    }

    public void setFitness(double fitness) {
        this.fitness = fitness;
    }

    public List<City> getCities() {
        return cities;
    }

    public double getFitness() {
        return fitness;
    }
}

class GeneticAlgorithm {
    private List<City> cities;
    private int populationSize;
    private double mutationRate;
    private Random random;

    public GeneticAlgorithm(List<City> cities, int populationSize, double mutationRate) {
        this.cities = cities;
        this.populationSize = populationSize;
        this.mutationRate = mutationRate;
        this.random = new Random();
    }

    public List<Individual> initializePopulation() {
        List<Individual> population = new ArrayList<>();
        for (int i = 0; i < populationSize; i++) {
            List<City> shuffledCities = new ArrayList<>(cities);
            Collections.shuffle(shuffledCities);
            population.add(new Individual(shuffledCities));
        }
        return population;
    }

    public Individual selection(List<Individual> population) {
        population.sort(Comparator.comparingDouble(Individual::getFitness));
        return population.get(0);
    }

    public Individual crossover(Individual parent1, Individual parent2) {
        List<City> childCities = new ArrayList<>();
        List<City> parent1Cities = parent1.getCities();
        List<City> parent2Cities = parent2.getCities();

        int start = random.nextInt(parent1Cities.size());
        int end = random.nextInt(parent1Cities.size());

        if (start > end) {
            int temp = start;
            start = end;
            end = temp;
        }

        for (int i = start; i <= end; i++) {
            childCities.add(parent1Cities.get(i));
        }

        for (City city : parent2Cities) {
            if (!childCities.contains(city)) {
                childCities.add(city);
            }
        }

        return new Individual(childCities);
    }

    public void mutate(Individual individual) {
        List<City> cities = individual.getCities();
        if (random.nextDouble() < mutationRate) {
            int index1 = random.nextInt(cities.size());
            int index2 = random.nextInt(cities.size());
            Collections.swap(cities, index1, index2);
        }
    }

    public Individual solve() {
        List<Individual> population = initializePopulation();
        int generations = 1000;

        for (int i = 0; i < generations; i++) {
            List<Individual> newPopulation = new ArrayList<>();

            for (int j = 0; j < populationSize; j++) {
                Individual parent1 = selection(population);
                Individual parent2 = selection(population);
                Individual child = crossover(parent1, parent2);
                mutate(child);
                newPopulation.add(child);
            }

            population = newPopulation;
        }

        return selection(population);
    }
}

public class Main {
    public static void main(String[] args) {
        List<City> cities = Arrays.asList(
                new City(60, 200), new City(180, 200), new City(80, 180),
                new City(140, 180), new City(20, 160), new City(100, 160),
                new City(200, 160), new City(140, 140), new City(40, 120),
                new City(100, 120), new City(180, 100), new City(60, 80),
                new City(120, 80), new City(180, 60), new City(20, 40),
                new City(100, 40), new City(200, 40), new City(20, 20),
                new City(60, 20), new City(160, 20)
        );

        GeneticAlgorithm ga = new GeneticAlgorithm(cities, 100, 0.01);
        Individual bestSolution = ga.solve();

        System.out.println("Best solution fitness: " + bestSolution.getFitness());
        System.out.println("Best solution path: " + bestSolution.getCities());
    }
}