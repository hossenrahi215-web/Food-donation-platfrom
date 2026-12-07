import java.util.*;

/** Base account type. Password material is a salted PBKDF2 hash, never plaintext. */
public abstract class User {
    private final String id;
    private String name, username, email, phone, address, salt, passwordHash, role;
    private boolean active = true;
    protected User(String id,String name,String username,String email,String phone,String address,String salt,String hash,String role) {
        this.id=id; this.name=name; this.username=username; this.email=email; this.phone=phone; this.address=address; this.salt=salt; this.passwordHash=hash; this.role=role;
    }
    public String getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
    public String getUsername(){return username;} public void setUsername(String v){username=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;} public String getAddress(){return address;} public void setAddress(String v){address=v;}
    public String getSalt(){return salt;} public String getPasswordHash(){return passwordHash;} public void setCredentials(String s,String h){salt=s;passwordHash=h;}
    public String getRole(){return role;} public boolean isActive(){return active;} public void setActive(boolean v){active=v;}
    public abstract String dashboard();
    public String encode(){return String.join("|", enc(id),enc(name),enc(username),enc(email),enc(phone),enc(address),enc(salt),enc(passwordHash),enc(role),Boolean.toString(active));}
    static String enc(String s){return Base64.getUrlEncoder().withoutPadding().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8));}
    static String dec(String s){return new String(Base64.getUrlDecoder().decode(s),java.nio.charset.StandardCharsets.UTF_8);}
    public static User decode(String line){String[] p=line.split("\\|",-1); String id=dec(p[0]), name=dec(p[1]), u=dec(p[2]),e=dec(p[3]),ph=dec(p[4]),a=dec(p[5]),salt=dec(p[6]),h=dec(p[7]),r=dec(p[8]); User x=switch(r){case "DONOR"->new Donor(id,name,u,e,ph,a,salt,h);case "RECIPIENT"->new Recipient(id,name,u,e,ph,a,salt,h);case "VOLUNTEER"->new Volunteer(id,name,u,e,ph,a,salt,h);default->new Admin(id,name,u,e,ph,a,salt,h);}; x.active=Boolean.parseBoolean(p[9]);return x;}
}
class Donor extends User { Donor(String i,String n,String u,String e,String p,String a,String s,String h){super(i,n,u,e,p,a,s,h,"DONOR");} public String dashboard(){return "Donor dashboard";} }
class Recipient extends User { Recipient(String i,String n,String u,String e,String p,String a,String s,String h){super(i,n,u,e,p,a,s,h,"RECIPIENT");} public String dashboard(){return "Recipient dashboard";} }
class Volunteer extends User { Volunteer(String i,String n,String u,String e,String p,String a,String s,String h){super(i,n,u,e,p,a,s,h,"VOLUNTEER");} public String dashboard(){return "Volunteer dashboard";} }
class Admin extends User { Admin(String i,String n,String u,String e,String p,String a,String s,String h){super(i,n,u,e,p,a,s,h,"ADMIN");} public String dashboard(){return "Admin dashboard";} }
