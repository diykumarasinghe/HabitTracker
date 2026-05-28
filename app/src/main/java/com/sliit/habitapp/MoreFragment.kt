package com.sliit.habitapp

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.google.android.material.card.MaterialCardView

class MoreFragment : Fragment() {
    
    private lateinit var cardSleep: MaterialCardView
    private lateinit var cardExercise: MaterialCardView
    private lateinit var cardHydration: MaterialCardView
    private lateinit var cardFoodManagement: MaterialCardView
    private lateinit var cardNotifications: MaterialCardView
    private lateinit var cardSettings: MaterialCardView
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_more, container, false)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initViews(view)
        setupClickListeners()
    }
    
    private fun initViews(view: View) {
        cardSleep = view.findViewById(R.id.cardSleep)
        cardExercise = view.findViewById(R.id.cardExercise)
        cardHydration = view.findViewById(R.id.cardHydration)
        cardFoodManagement = view.findViewById(R.id.cardFoodManagement)
        cardNotifications = view.findViewById(R.id.cardNotifications)
        cardSettings = view.findViewById(R.id.cardSettings)
    }
    
    private fun setupClickListeners() {
        // Sleep tracking
        cardSleep.setOnClickListener {
            // Navigate to sleep tracking (not implemented yet)
            android.widget.Toast.makeText(requireContext(), "Sleep tracking coming soon! 😴", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        // Exercise tracking
        cardExercise.setOnClickListener {
            // Navigate to exercise tracking (not implemented yet)
            android.widget.Toast.makeText(requireContext(), "Exercise tracking coming soon! 💪", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        // Hydration tracking
        cardHydration.setOnClickListener {
            findNavController().navigate(R.id.hydrationFragment)
        }
        
        // Food Management
        cardFoodManagement.setOnClickListener {
            // Navigate to food management (not implemented yet)
            android.widget.Toast.makeText(requireContext(), "Food tracking coming soon! 🍎", android.widget.Toast.LENGTH_SHORT).show()
        }
        
        // Notifications
        cardNotifications.setOnClickListener {
            val intent = Intent(requireContext(), NotificationActivity::class.java)
            startActivity(intent)
        }
        
        // Settings
        cardSettings.setOnClickListener {
            val intent = Intent(requireContext(), SettingsActivity::class.java)
            startActivity(intent)
        }
    }
}
