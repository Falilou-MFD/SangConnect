package com.sangconnect.service;

import com.sangconnect.entity.BloodGroup;
import org.springframework.stereotype.Service;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static com.sangconnect.entity.BloodGroup.*;

/** Qui peut donner à qui (CAN_GIVE_TO du fichier HTML d'origine). */
@Service
public class CompatibilityService {

    private static final Map<BloodGroup, List<BloodGroup>> CAN_GIVE_TO = new EnumMap<>(BloodGroup.class);
    static {
        CAN_GIVE_TO.put(O_NEG, List.of(O_NEG));
        CAN_GIVE_TO.put(O_POS, List.of(O_NEG, O_POS));
        CAN_GIVE_TO.put(A_NEG, List.of(A_NEG, O_NEG));
        CAN_GIVE_TO.put(A_POS, List.of(A_POS, A_NEG, O_POS, O_NEG));
        CAN_GIVE_TO.put(B_NEG, List.of(B_NEG, O_NEG));
        CAN_GIVE_TO.put(B_POS, List.of(B_POS, B_NEG, O_POS, O_NEG));
        CAN_GIVE_TO.put(AB_NEG, List.of(AB_NEG, A_NEG, B_NEG, O_NEG));
        CAN_GIVE_TO.put(AB_POS, List.of(O_NEG, O_POS, A_NEG, A_POS, B_NEG, B_POS, AB_NEG, AB_POS));
    }

    /** National-ish donor pool by type (POOL du fichier d'origine) — à terme, remplacer par un COUNT réel sur la table donor. */
    private static final Map<BloodGroup, Integer> POOL = new EnumMap<>(BloodGroup.class);
    static {
        POOL.put(O_NEG, 430); POOL.put(O_POS, 3100);
        POOL.put(A_NEG, 260); POOL.put(A_POS, 1800);
        POOL.put(B_NEG, 190); POOL.put(B_POS, 1500);
        POOL.put(AB_NEG, 60); POOL.put(AB_POS, 240);
    }

    public List<BloodGroup> compatibleDonorsFor(BloodGroup recipientGroup) {
        return CAN_GIVE_TO.get(recipientGroup);
    }

    public boolean canDonorGiveTo(BloodGroup donorGroup, BloodGroup recipientGroup) {
        return CAN_GIVE_TO.get(recipientGroup).contains(donorGroup);
    }

    /** Estimation du nombre de donneurs compatibles à proximité (12% du pool, comme dans l'original). */
    public int estimateNotifiedCount(BloodGroup group) {
        int sum = CAN_GIVE_TO.get(group).stream().mapToInt(POOL::get).sum();
        return Math.round(sum * 0.12f);
    }
}
