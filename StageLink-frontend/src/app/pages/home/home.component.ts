
import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [
    CommonModule,
    RouterLink
  ],
  templateUrl: './home.component.html',
  styleUrl: './home.component.css'
})
export class HomeComponent {

  features = [
    {
      icon: '🔎',
      title: 'Find Internship Offers',
      description: 'Discover internship opportunities that match your interests and skills.'
    },
    {
      icon: '📄',
      title: 'Apply Easily',
      description: 'Submit applications and track their progress from one place.'
    },
    {
      icon: '🏢',
      title: 'Connect with Companies',
      description: 'Discover companies and access opportunities to gain professional experience.'
    }
  ];

  steps = [
    {
      number: '01',
      title: 'Create an Account',
      description: 'Register as a student and complete your profile.'
    },
    {
      number: '02',
      title: 'Explore Opportunities',
      description: 'Browse internship offers published by companies.'
    },
    {
      number: '03',
      title: 'Apply and Track',
      description: 'Submit your application and follow its status.'
    }
  ];

}
