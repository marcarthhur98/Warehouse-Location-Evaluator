import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
public class WarehouseEvaluator {

    public long calculateScore(WarehouseCandidate candidate, Customer[] customers){
        long score = 0;
        for(Customer customer: customers){
           score += (long)( Math.abs(candidate.getX() - customer.getX())
                   + Math.abs(candidate.getY() - customer.getY()) )
                   * customer.getDemand();
        }
        return score;
    }

    public long[] evaluateSequential(WarehouseCandidate[] candidates, Customer[] customers){
        long[] scores = new long[candidates.length];
        for(int i = 0; i < candidates.length; i++){
            scores[i] = calculateScore(candidates[i], customers);
        }
        return scores;
    }

    public int findBestCandidate(WarehouseCandidate[] candidates, long[] scores){
        long smallest = scores[0];
        int position = 0;
        for(int i = 1; i < candidates.length;i++){
            if(scores[i] <= smallest ){
                if(scores[i] == smallest){
                    if(candidates[i].getId() < candidates[position].getId()){
                        position = i;
                    }
                } else{
                    smallest = scores[i];
                    position = i;
                }
            }
        }
        return position;
    }
    int[] parseLine(String line, int fieldCount){

        if(!line.matches("[0-9+\\- \\t]+")) {
            System.out.println("ERROR: Invalid input file.");
            System.exit(1);
        }
        line = line.replaceAll("^[ \\t]+|[ \\t]+$","");
        String[] fields = line.split("[ \\t]+");
        if(fields.length != fieldCount){
            System.out.println("ERROR: Invalid input file.");
            System.exit(1);
        }
        for(String token : fields){
            if(!token.matches("[+-]?[0-9]+")){
                System.out.println("ERROR: Invalid input file.");
                System.exit(1);
            }
        }
        int[] values = new int[fieldCount];
        for(int i = 0; i < fields.length; i++){
            values[i] = Integer.parseInt(fields[i]);
        }
        return values;
    }
    boolean validBounds(int value, int min, int max){
        if(value < min || value > max){
            return false;
        }else{
            return true;
        }
    }

    InputData processInput(String input){
        ArrayList<String> lines = new ArrayList<>();
        try(BufferedReader reader = Files.newBufferedReader(
                Path.of(input), StandardCharsets.UTF_8)) {
            String line;
            while((line = reader.readLine()) != null) {
                lines.add(line);
            }
        } catch(IOException e) {
            System.out.println("ERROR: Cannot read input file.");
            System.exit(1);
        }
        if(lines.isEmpty()){
            System.out.println("ERROR: Invalid input file.");
            System.exit(1);
        }

        try{
            String firstLine = lines.get(0);
            int[] counts = parseLine(firstLine,2);

            int candidateCount = counts[0];
            int customerCount = counts[1];

            if(!validBounds(candidateCount,1,1000)){
                System.out.println("ERROR: Invalid input file.");
                System.exit(1);
            }
            if(!validBounds(customerCount,1,10000)){
                System.out.println("ERROR: Invalid input file.");
                System.exit(1);
            }

            if(!(lines.size() == 1 + candidateCount + customerCount)){
                System.out.println("ERROR: Invalid input file.");
                System.exit(1);
            }

            WarehouseCandidate[] warehouseCandidates = new WarehouseCandidate[candidateCount];
            Customer[] customers = new Customer[customerCount];

            for(int i = 0; i < candidateCount; i++){
                int[] candidateVals = parseLine(lines.get(i+1),2);
                int x = candidateVals[0];
                int y = candidateVals[1];

                if(!validBounds(x,0,1000000)
                        || !validBounds(y,0,1000000)){
                    System.out.println("ERROR: Invalid input file.");
                    System.exit(1);
                }

                warehouseCandidates[i] = new WarehouseCandidate(i+1, x, y);
            }

            for(int i = 0; i < customerCount; i++){
                int[] customerVals = parseLine(lines.get(1+candidateCount+i),3);
                int x = customerVals[0];
                int y = customerVals[1];
                int demand = customerVals[2];

                if(!validBounds(x,0,1000000)
                        || !validBounds(y,0,1000000)
                        || !validBounds(demand,0,1000000)){
                    System.out.println("ERROR: Invalid input file.");
                    System.exit(1);
                }

                customers[i] = new Customer(x,y,demand);

            }
            return new InputData(warehouseCandidates,customers);

        }catch(NumberFormatException e){
            System.out.println("ERROR: Invalid input file.");
            System.exit(1);
        }
        return null;
    }

    void validateArguments(String[] args) {
        if(args.length != 3 && args.length != 4) {
            System.out.println("ERROR: Invalid arguments.");
            System.exit(1);
        }

        if(args[2].equals("sequential")) {
            if(args.length != 3) {
                System.out.println("ERROR: Invalid arguments.");
                System.exit(1);
            }
        } else if (args[2].equals("parallel")) {
            if(args.length != 4) {
                System.out.println("ERROR: Invalid arguments.");
                System.exit(1);
            }
            if(!args[3].matches("[+-]?[0-9]")) {
                System.out.println("ERROR: Invalid arguments.");
                System.exit(1);
            }
            try{
                int workerCount = Integer.parseInt(args[3]);

                if(workerCount < 1 || workerCount > 8) {
                    System.out.println("ERROR: Invalid arguments.");
                    System.exit(1);
                }
            } catch (NumberFormatException e) {
                System.out.println("ERROR: Invalid arguments.");
                System.exit(1);
            }
        } else{
            System.out.println("ERROR: Invalid arguments.");
            System.exit(1);
        }
    }

     static void printReport(String outputPath,  WarehouseCandidate[] candidates, long[] scores, int best){
        try(BufferedWriter writer = Files.newBufferedWriter(
                Path.of(outputPath), StandardCharsets.UTF_8)) {
            writer.write("WAREHOUSE LOCATION REPORT");
            writer.newLine();
            writer.write("CANDIDATE SCORE");
            writer.newLine();

            for(int i = 0; i < candidates.length; i++){
                writer.write(candidates[i].getId() + " " + scores[i]);
                writer.newLine();
            }
            writer.write("BEST " + candidates[best].getId() + " " + scores[best]);
            writer.newLine();

        } catch(IOException e){
            System.out.println("ERROR: Cannot write output file.");
            System.exit(1);
        }
    }

    public static void main(String[] args) {
        WarehouseEvaluator evaluator = new WarehouseEvaluator();
        evaluator.validateArguments(args);
        InputData data = evaluator.processInput(args[0]);
        Customer[] customers = data.getCustomers();
        WarehouseCandidate[] candidates = data.getWarehouseCandidates();
        if(args[2].equals("sequential")){
            long[] scores = evaluator.evaluateSequential(candidates, customers);
            int best = evaluator.findBestCandidate(candidates,scores);
            printReport(args[1], candidates, scores, best);
        }

    }

}

class InputData {
    private final WarehouseCandidate[] warehouseCandidates;
    private final Customer[] customers;

    public InputData(WarehouseCandidate[] warehouseCandidates, Customer[] customers){
        this.warehouseCandidates = warehouseCandidates;
        this.customers = customers;
    }

    public WarehouseCandidate[] getWarehouseCandidates() {
        return warehouseCandidates;
    }

    public Customer[] getCustomers() {
        return customers;
    }
}

 class Customer {
    private final int x;
    private final int y;
    private final int demand;

    public Customer(int x, int y, int demand){
        this.x = x;
        this.y = y;
        this.demand = demand;
    }
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
    public int getDemand(){
        return demand;
    }
}

class WarehouseCandidate{
    private final int id;
    private final int x;
    private final int y;

    public WarehouseCandidate(int id, int x, int y){
        this.id = id;
        this.x = x;
        this.y = y;
    }

    public int getId(){
        return id;
    }
    public int getX(){
        return x;
    }
    public int getY(){
        return y;
    }
}



