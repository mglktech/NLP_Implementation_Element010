package classes.jobs;

public class Range{
  int lower, upper;
  public Range(int lower, int upper){
    this.lower = lower;
    this.upper = upper;
  }
  public int getMin() {
    return lower;
  }
  public int getMax() {
    return upper;
  }
  public String toString() {
    return String.format("%d to %d", lower, upper);
  }
}
