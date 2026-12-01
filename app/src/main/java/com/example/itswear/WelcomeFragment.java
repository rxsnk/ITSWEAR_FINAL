package com.example.itswear;

import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class WelcomeFragment extends Fragment {

    private KeepAspectRatioVideoView videoViewBackground;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable transitionRunnable;

    public WelcomeFragment() {
        // Required empty public constructor
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_welcome, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        videoViewBackground = view.findViewById(R.id.videoViewBackground);
        if (videoViewBackground != null) {
            Uri videoUri = Uri.parse("android.resource://" + requireContext().getPackageName() + "/" + R.raw.itswear);
            videoViewBackground.setVideoURI(videoUri);

            transitionRunnable = this::navigateToSignIn;

            videoViewBackground.setOnPreparedListener(mp -> {
                videoViewBackground.setVideoSize(mp.getVideoWidth(), mp.getVideoHeight());
                videoViewBackground.start();

                // Cut the animation short and transition to Sign In after 3 seconds (3000ms)
                // You can change 3000 to any time in milliseconds (e.g. 2000 for 2s, 4000 for 4s)
                handler.postDelayed(transitionRunnable, 3000);
            });

            // Fallback if video is shorter than 3 seconds
            videoViewBackground.setOnCompletionListener(mp -> {
                handler.removeCallbacks(transitionRunnable);
                navigateToSignIn();
            });
        }
    }

    private void navigateToSignIn() {
        if (isAdded() && getActivity() instanceof MainActivity) {
            // Remove callbacks to avoid duplicate transitions
            handler.removeCallbacks(transitionRunnable);
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new SignInFragment())
                    .commit();
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        handler.removeCallbacks(transitionRunnable);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (videoViewBackground != null && !videoViewBackground.isPlaying()) {
            videoViewBackground.start();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(transitionRunnable);
        if (videoViewBackground != null && videoViewBackground.isPlaying()) {
            videoViewBackground.pause();
        }
    }
}
