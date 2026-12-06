/** Shahina
throw when customer ID doesn't exist */
package exception;
public class CustomerNotFoundException extends Exception {
    public CustomerNotFoundException(String message) { 
     super(message); 
  }
}
