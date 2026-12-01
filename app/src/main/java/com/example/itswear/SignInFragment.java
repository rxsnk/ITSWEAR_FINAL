package com.example.itswear;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class SignInFragment extends Fragment {

    private FirebaseAuth mAuth;

    // Converts numeric Student ID (e.g., 59812345) into a valid email format for Firebase
    private String toFirebaseEmail(String studentId) {
        return studentId.trim() + "@itswear.hcdc.edu.ph";
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_sign_in, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        TextInputEditText etIdNumber = view.findViewById(R.id.et_id_number);
        TextInputEditText etPassword = view.findViewById(R.id.et_password);
        MaterialButton btnLogIn = view.findViewById(R.id.btn_log_in);
        MaterialButton btnEnterGuest = view.findViewById(R.id.btn_enter_guest);
        TextView tvLinkSignUp = view.findViewById(R.id.tv_link_sign_up);

        // 1. Log In with Student ID Number + Password
        btnLogIn.setOnClickListener(v -> {
            String studentId = etIdNumber.getText() != null ? etIdNumber.getText().toString().trim() : "";
            String password = etPassword.getText() != null ? etPassword.getText().toString().trim() : "";

            if (studentId.isEmpty()) {
                etIdNumber.setError("Enter your Student ID Number");
                return;
            }
            if (password.isEmpty()) {
                etPassword.setError("Enter your password");
                return;
            }

            btnLogIn.setEnabled(false);
            String mappedEmail = toFirebaseEmail(studentId);

            mAuth.signInWithEmailAndPassword(mappedEmail, password)
                    .addOnCompleteListener(requireActivity(), task -> {
                        btnLogIn.setEnabled(true);
                        if (task.isSuccessful()) {
                            Toast.makeText(requireContext(), "Welcome back, " + studentId + "!", Toast.LENGTH_SHORT).show();
                            navigateToHome();
                        } else {
                            String errorMsg = task.getException() != null ? task.getException().getLocalizedMessage() : "Authentication failed";
                            Toast.makeText(requireContext(), "Sign in failed: " + errorMsg, Toast.LENGTH_LONG).show();
                        }
                    });
        });

        // 2. Guest Access (Instant & Reliable)
        btnEnterGuest.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), StoreActivity.class);
            intent.putExtra(StoreActivity.EXTRA_USER_NAME, "Guest User");
            intent.putExtra(StoreActivity.EXTRA_STUDENT_ID, "Guest Session");
            startActivity(intent);
            if (getActivity() != null) {
                getActivity().finish();
            }
        });

        // 3. Go to Sign Up screen
        tvLinkSignUp.setOnClickListener(v -> {
            // Change SignUpFragment to your actual Sign Up fragment class name if different
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new SignUpFragment())
                    .addToBackStack(null)
                    .commit();
        });


    }

    private void navigateToHome() {
        // Change HomeFragment to your main catalog/store fragment class name if different
        getParentFragmentManager().beginTransaction()
                .replace(R.id.fragment_container, new HomeFragment())
                .commit();
    }
}