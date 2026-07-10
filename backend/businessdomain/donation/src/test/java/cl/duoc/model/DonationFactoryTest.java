package cl.duoc.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DonationFactoryTest {

    @Test
    void createMonetaryDonation_ShouldReturnMonetaryDonation() {
        CampaignModel campaign = new CampaignModel();
        Donation donation = DonationFactory.createMonetaryDonation(campaign, "Donor", "Desc", 100.0, "USD");
        
        assertTrue(donation instanceof MonetaryDonation);
        assertEquals(100.0, ((MonetaryDonation)donation).getAmount());
        assertEquals("USD", ((MonetaryDonation)donation).getCurrency());
    }

    @Test
    void createObjectDonation_ShouldReturnObjectDonation() {
        CampaignModel campaign = new CampaignModel();
        Donation donation = DonationFactory.createObjectDonation(campaign, "Donor", "Desc", "Laptop", "Tech", 500.0, 1);
        
        assertTrue(donation instanceof ObjectDonation);
        assertEquals("Laptop", ((ObjectDonation)donation).getObjectName());
        assertEquals("Tech", ((ObjectDonation)donation).getCategory());
    }

    @Test
    void createDonationFromData_WithMissingMonetaryParameters_ShouldThrowException() {
        CampaignModel campaign = new CampaignModel();
        assertThrows(IllegalArgumentException.class, () ->
            DonationFactory.createDonationFromData(
                DonationFactory.DonationType.MONETARY, campaign, "Donor", "Desc"
            )
        );
    }

    @Test
    void createDonationFromData_WithMissingObjectParameters_ShouldThrowException() {
        CampaignModel campaign = new CampaignModel();
        assertThrows(IllegalArgumentException.class, () ->
            DonationFactory.createDonationFromData(
                DonationFactory.DonationType.OBJECT, campaign, "Donor", "Desc"
            )
        );
    }
}
