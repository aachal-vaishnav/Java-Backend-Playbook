package exceptions;

public class Arithmetic {
    public static void main(String[] args) {
        int i = 18;
        int j = 0;
        try{
            //this statement throw error, but we handle it in try block,
            // we try to apply here in case something wrong exception throw and catch by catch block
            int ans = i/j;
            System.out.println(ans);
        } catch (ArithmeticException e) {
            throw new ArithmeticException("Denominator is 0:-> we cant divide by 0");
        }catch (RuntimeException e) {
            throw new RuntimeException(e);
        } catch (Exception e) {
            System.out.println("Exception Occur"); //exception catch
        }
        finally {
            //this block runs everytime irrespective of whether error occur or not.
            System.out.println(i);
        }
    }
}