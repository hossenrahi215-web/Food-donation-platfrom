public class Delivery {
    String id,requestId,donationId,volunteerId,assigned,pickupDate,deliveryDate,status;
    Delivery(String...p){id=p[0];requestId=p[1];donationId=p[2];volunteerId=p[3];assigned=p[4];pickupDate=p[5];deliveryDate=p[6];status=p[7];}
    String encode(){return String.join("|",User.enc(id),User.enc(requestId),User.enc(donationId),User.enc(volunteerId),User.enc(assigned),User.enc(pickupDate),User.enc(deliveryDate),User.enc(status));}
    static Delivery decode(String s){String[]p=s.split("\\|",-1);return new Delivery(User.dec(p[0]),User.dec(p[1]),User.dec(p[2]),User.dec(p[3]),User.dec(p[4]),User.dec(p[5]),User.dec(p[6]),User.dec(p[7]));}
    public String toString(){return id+" | request "+requestId+" | donation "+donationId+" | volunteer "+(volunteerId.isEmpty()?"unassigned":volunteerId)+" | "+status;}
}
