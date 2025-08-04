package com.example.ecommercewithjpa.Service;


import com.example.ecommercewithjpa.Repository.UserRepository;
import com.example.ecommercewithjpa.Model.User;
import fr.dudie.nominatim.client.JsonNominatimClient;
import fr.dudie.nominatim.model.Address;
import jakarta.mail.Message;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.apache.http.client.HttpClient;
import org.apache.http.conn.ClientConnectionManager;
import org.apache.http.conn.scheme.Scheme;
import org.apache.http.conn.scheme.SchemeRegistry;
import org.apache.http.conn.ssl.SSLSocketFactory;
import org.apache.http.impl.client.DefaultHttpClient;
import org.apache.http.impl.conn.SingleClientConnManager;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.util.List;
import java.util.Objects;
import java.util.Properties;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public List<User> getAllUsers(){
        return userRepository.findAll();
    }

    public Boolean addUser(User user){

        if(!setLocation(user)){
            return false;
        }
        user.setIs_verified(false);
        user.setIs_subscribed(false);
        sendOTP(user.getId());
        userRepository.save(user);
        return true;
    }

    public String updateUser(User user){
        User oldUser = userRepository.getById(user.getId());
        if(oldUser == null){
            return "User_Not_Found";
        }
        oldUser.setUserLocation(user.getUserLocation());
        if (!setLocation(user)){
            return "Location_Not_Valid";
        }
        oldUser.setEmail(user.getEmail());
        oldUser.setPassword(user.getPassword());
        oldUser.setTitle(user.getTitle());
        oldUser.setUsername(user.getUsername());
        userRepository.save(oldUser);
        return "Updated";
    }

    public Boolean deleteUser(Integer id){
        User user = userRepository.getById(id);
        if(user == null){
            return false;
        }
        userRepository.delete(user);
        return true;
    }




    public Boolean setLocation(User user){

        final SchemeRegistry registry = new SchemeRegistry();
        registry.register(new Scheme("https", SSLSocketFactory.getSocketFactory(), 443));
        final ClientConnectionManager connexionManager = new SingleClientConnManager(null, registry);
        final HttpClient httpClient = new DefaultHttpClient(connexionManager, null);
        JsonNominatimClient searchClient = new JsonNominatimClient("https://nominatim.openstreetmap.org/",httpClient,"Email@gmail.com");
        try {
            List<Address> addresses = searchClient.search(user.getUserLocation());
            user.setUserLocation(addresses.get(0).getLatitude() + "," + addresses.get(0).getLongitude() );
            userRepository.save(user);
        }catch (Exception e){
            return false;
        }
        return true;


    }



    public void sendEmail(String email, String name, String title,String subject,String message){



        Properties props = new Properties();
        props.put("mail.smtp.host", "smtp-relay.brevo.com"); // Gmail SMTP host
        props.put("mail.smtp.port", "587"); // TLS port
        props.put("mail.smtp.auth", "true"); // Enable authentication
        props.put("mail.smtp.starttls.enable", "true"); // Enable STARTTLS
        System.setProperty("mail.smtp.ssl.protocols", "TLSv1.2");
        Session session = Session.getInstance(props,
                new jakarta.mail.Authenticator() {
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication("","");  // mail data is removed
                    }
                });
        try {
            Message msg = new MimeMessage(session);

            msg.addRecipient(Message.RecipientType.TO,
                    new InternetAddress(email, title.toLowerCase().substring(0,1).toUpperCase()+", " + name));
            msg.setFrom(new InternetAddress("", "Admin")); // mail data is removed
            msg.setSubject(subject);
            msg.setText(message);

            Transport.send(msg);
        }  catch (UnsupportedEncodingException e) {
            System.out.println("UnsupportedEncodingException: " + e.getMessage());
        }
        catch (Exception e){
            System.out.println("Exception: " + e.getMessage());
        }

    }

    public void sendOTP(Integer id){
        User receiver = userRepository.getById(id);

        receiver.setOtp((int) (Math.random() *100000));


        sendEmail(receiver.getEmail(),receiver.getUsername(),receiver.getTitle(),"Verify your account with E-commerce", "Hi " +  receiver.getTitle()+". "+receiver.getUsername() + ",\n\n" +
                "Your verification code is:\n\n" +
                receiver.getOtp() + "\n\n" +
                "Please do not share this code with anyone.\n" +
                "The OTP is valid for for 3 tries only.\n\n" +
                "Thank you for using E-commerce.\n\n" +
                "Best regards,\n" +
                "E-commerce Team");
    }


    public String verifyUser(Integer id,String password, Integer OTP){
        User user = userRepository.getById(id);

        if (user == null || !password.equals(user.getPassword())) {
            return "User_Not_Found_OR_Wrong_Password";
        }

        if (user.getIs_verified()) {
            return "Already_Verified";
        }

        if (Objects.equals(user.getOtp(), OTP)) {
            user.setIs_verified(true);
            userRepository.save(user);
            return "Verified";
        }

        user.setOtp_tries(user.getOtp_tries() + 1);
        if (user.getOtp_tries() >= 3) {
            user.setOtp((int) (Math.random() * 100000));
            userRepository.save(user);
            return "OTP_Limit";
        }

        userRepository.save(user);
        return "Wrong_OTP";

    }

    public String requestOTP(Integer id,String password){
        User user = userRepository.getById(id);

        if (user == null || !password.equals(user.getPassword())) {
            return "User_Not_Found_OR_Wrong_Password";
        }

        if (user.getIs_verified()) {
            return "Already_Verified";
        }

        if (user.getOtps() >= 6) {
            return "OTP_Limit";
        }

        sendOTP(user.getId());
        user.setOtps(user.getOtps() + 1);
        user.setOtp_tries(0);
        userRepository.save(user);
        return "OTP_Sent";
    }

    public String subscribe(Integer id, String password){
        User user = userRepository.getById(id);

        if (user == null || !password.equals(user.getPassword())) {
            return "User_Not_Found_OR_Wrong_Password";
        }

        if (!user.getIs_verified()) {
            return "Not_Verified";
        }

        if (user.getIs_subscribed()) {
            return "Already_Subscribed";
        }

        if (user.getBalance() < 60) {
            return "Insufficient_Balance";
        }

        user.setIs_subscribed(true);
        user.setBalance(user.getBalance() - 60);
        userRepository.save(user);
        return "Subscribed";

    }

    public String addBalanceCreditCard(Integer id,String password, Double amount){
        if (amount <= 0){
            return "Invalid_Amount";
        }

        User user = userRepository.getById(id);
        if (user == null || !password.equals(user.getPassword())) {
            return "User_Not_Found_OR_Wrong_Password";
        }
        if (!user.getIs_verified()) {
            return "User_Not_Verified";
        }
        user.setBalance(user.getBalance() + amount);
        userRepository.save(user);
        return "Added";
    }

}
