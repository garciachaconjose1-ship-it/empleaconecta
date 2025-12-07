package com.empleaconecta.service;

import com.empleaconecta.exception.BadRequestException;
import com.empleaconecta.exception.ResourceNotFoundException;
import com.empleaconecta.model.Role;
import com.empleaconecta.model.Skill;
import com.empleaconecta.repository.RoleRepository;
import com.empleaconecta.repository.SkillRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdminConfigService {

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private RoleRepository roleRepository;

    public List<Skill> getAllSkills() {
        return skillRepository.findAll();
    }

    public Skill getSkillById(Long id) {
        return skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id));
    }

    @Transactional
    public Skill createSkill(String name, String category) {
        if (skillRepository.findByName(name).isPresent()) {
            throw new BadRequestException("Ya existe una habilidad con ese nombre");
        }
        Skill skill = new Skill();
        skill.setName(name);
        skill.setCategory(category);
        return skillRepository.save(skill);
    }

    @Transactional
    public Skill updateSkill(Long id, String name, String category) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id));
        
        // Verifica si el nombre ya existe en otra habilidad
        skillRepository.findByName(name).ifPresent(existingSkill -> {
            if (!existingSkill.getId().equals(id)) {
                throw new BadRequestException("Ya existe una habilidad con ese nombre");
            }
        });
        
        skill.setName(name);
        skill.setCategory(category);
        return skillRepository.save(skill);
    }

    @Transactional
    public void deleteSkill(Long id) {
        Skill skill = skillRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Skill", "id", id));
        skillRepository.delete(skill);
    }

    // Roles Management
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
    }

    @Transactional
    public Role createRole(String name, String description) {
        if (roleRepository.existsByName(name)) {
            throw new BadRequestException("Ya existe un rol con ese nombre");
        }
        Role role = new Role();
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    @Transactional
    public Role updateRole(Long id, String name, String description) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        
        // Verifica si el nombre ya existe en otro rol
        roleRepository.findByName(name).ifPresent(existingRole -> {
            if (!existingRole.getId().equals(id)) {
                throw new BadRequestException("Ya existe un rol con ese nombre");
            }
        });
        
        role.setName(name);
        role.setDescription(description);
        return roleRepository.save(role);
    }

    @Transactional
    public void deleteRole(Long id) {
        Role role = roleRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "id", id));
        
        // No permite eliminar roles del sistema básicos
        if (role.getName().equals("ROLE_ADMIN") || 
            role.getName().equals("ROLE_COMPANY") || 
            role.getName().equals("ROLE_CANDIDATE")) {
            throw new BadRequestException("No se puede eliminar un rol del sistema básico");
        }
        
        roleRepository.delete(role);
    }
}

